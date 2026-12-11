package com.eurasia.pro_skill.application;

import com.eurasia.pro_skill.common.BusinessException;
import com.eurasia.pro_skill.domain.Hold;
import com.eurasia.pro_skill.entity.HoldEntity;
import com.eurasia.pro_skill.entity.InventoryEntity;
import com.eurasia.pro_skill.entity.SkuEntity;
import com.eurasia.pro_skill.entity.WarehouseLocationEntity;
import com.eurasia.pro_skill.mapper.HoldMapper;
import com.eurasia.pro_skill.mapper.InventoryMapper;
import com.eurasia.pro_skill.mapper.SkuMapper;
import com.eurasia.pro_skill.mapper.WarehouseLocationMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;

// 预约占库存。扣库存的 SQL 已经写好。缓存、锁、防重复提交三处已补，见 docs/redis-实战/任务书.html。
@Service
@RequiredArgsConstructor
public class HoldService {

    private static final Logger log = LoggerFactory.getLogger(HoldService.class);

    // 读完数量后停一下，两个人才能同时读到旧数。锁补上以后这行留着，用来看第二个人在等。
    static final long PAUSE_MS = 800;

    private static final long IDEM_TTL_MS = 24L * 60 * 60 * 1000; // 一天内重发同一个键都算重复

    private final HoldMapper holdMapper;
    private final InventoryMapper inventoryMapper;
    private final SkuMapper skuMapper;
    private final WarehouseLocationMapper locationMapper;
    private final LessonRedis redis; // 三处 TODO 都用这个对象：get、set、delete、setIfAbsent
    private final StockLock stockLock; // 一个格子一把锁，值是 hold:随机串
    private final TransactionTemplate transactionTemplate; // 锁要在事务外面拿，所以扣库存单独开事务

    // GET /holds/quantity?skuCode=&locationCode=
    public int quantity(String skuCode, String locationCode) {
        SkuEntity sku = requireSku(skuCode); // 编码换成 sku 表的那一行
        WarehouseLocationEntity location = requireLocation(locationCode); // 库位编码换成库位那一行
        // 缓存：先 GET holdqty:货品主键:库位主键。有值就直接用，不再查库。
        String cacheKey = "holdqty:" + sku.getId() + ":" + location.getId();
        String cached = redis.get(cacheKey);
        if (cached != null) {
            return Integer.valueOf(cached);
        }
        InventoryEntity row = inventoryMapper.getBySkuAndLocation(sku.getId(), location.getId()); // 未命中才查 inventory
        int quantity = row == null ? 0 : row.getQuantity(); // 这个格子没有这种货就是 0
        redis.set(cacheKey, Integer.toString(quantity)); // 回填缓存，下一次直接命中
        return quantity;
    }

    // POST /holds。idempotencyKey 来自请求头 Idempotency-Key，可以不带。
    public Hold create(String idempotencyKey, String skuCode, String locationCode, int quantity) {
        // 防重：同一个 Idempotency-Key 只处理一次。第一次先占一个空值，提交后写成单号。
        String idemKey = null;
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            idemKey = "idem:hold:" + idempotencyKey;
            if (!redis.setIfAbsent(idemKey, "", IDEM_TTL_MS)) {
                String holdNo = redis.get(idemKey);
                HoldEntity old = holdNo == null ? null : holdMapper.getByHoldNo(holdNo);
                if (old == null) {
                    throw new BusinessException("HOLD_IN_PROGRESS", "上一次预约还没完成，请重试");
                }
                // 第二次把第一次那张单原样返回，不再扣库存
                return toHold(old, skuMapper.getById(old.getSkuId()).getCode(),
                        locationMapper.getById(old.getLocationId()).getCode());
            }
        }

        SkuEntity sku = requireSku(skuCode);
        WarehouseLocationEntity location = requireLocation(locationCode);
        // 锁：在事务外面拿。别人拿着就等，拿不到抛 STOCK_LOCKED，同时放开防重键让请求能重试。
        String lockKey = "lock:hold:" + sku.getId() + ":" + location.getId();
        String owner;
        try {
            owner = stockLock.acquire(lockKey, "hold"); // 值形如 hold:uuid，日志里能看出是哪一次加的
        } catch (RuntimeException e) {
            if (idemKey != null) {
                redis.delete(idemKey);
            }
            throw e;
        }
        final String keyForDeduct = idemKey;
        try {
            return transactionTemplate.execute(status -> deduct(sku, location, quantity, keyForDeduct)); // 这个事务里读数量、改数量、插入预约
        } finally {
            stockLock.release(lockKey, owner); // 事务结束了（提交或回滚）再放，只删自己的标记
        }
    }

    public List<Hold> list() {
        List<Hold> result = new ArrayList<>();
        for (HoldEntity entity : holdMapper.list()) { // stock_hold 全部行，新的在前
            SkuEntity sku = skuMapper.getById(entity.getSkuId()); // sku_id 换成编码，页面上不显示主键
            WarehouseLocationEntity location = locationMapper.getById(entity.getLocationId());
            result.add(toHold(entity, sku.getCode(), location.getCode()));
        }
        return result;
    }

    // 读到数量，够就减掉，并插入一行预约。调用前已经在事务里。
    private Hold deduct(SkuEntity sku, WarehouseLocationEntity location, int quantity, String idemKey) {
        InventoryEntity inventory = inventoryMapper.getBySkuAndLocation(sku.getId(), location.getId()); // 这一格的库存行
        int current = inventory == null ? 0 : inventory.getQuantity(); // 没有这一行就是 0
        pause(); // 停在读完、还没写之前
        if (current < quantity) { // 剩下的不够这次预留
            throw new BusinessException("INSUFFICIENT_STOCK", "INSUFFICIENT_STOCK：剩下 " + current + "，不够预留 " + quantity);
        }
        int next = current - quantity; // 预留之后格子上还剩多少
        inventoryMapper.updateQuantity(inventory.getId(), next); // 按 id 写成 next，不看 version。两个人同时读到旧数时，会写成同一个结果
        HoldEntity entity = new HoldEntity();
        entity.setHoldNo("PENDING"); // 先占个位，插入后才有主键
        entity.setSkuId(sku.getId());
        entity.setLocationId(location.getId());
        entity.setQuantity(quantity);
        holdMapper.insert(entity); // 主键写回 entity.id，返回的 int 是 1
        String holdNo = "HOLD-" + entity.getId(); // 单号用主键
        holdMapper.updateHoldNo(entity.getId(), holdNo); // 把 PENDING 改成 HOLD-主键
        entity.setHoldNo(holdNo);
        // 缓存：登记到事务提交之后再 DEL。提交前就删的话，别人会把还没提交的旧数再写进缓存。
        String cacheKey = "holdqty:" + sku.getId() + ":" + location.getId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() { // 回滚时不执行，缓存里本来就是对的
                redis.delete(cacheKey);
                if (idemKey != null) {
                    redis.set(idemKey, holdNo); // 成功后防重键的值变成这张单的单号
                }
            }

            @Override
            public void afterCompletion(int status) { // 提交、回滚都会调用
                if (status != STATUS_COMMITTED && idemKey != null) {
                    redis.delete(idemKey); // 没提交成功，让重发能再试
                }
            }
        });
        log.info("预留 {} 个，库存从 {} 改成 {}，单号 {}", quantity, current, next, holdNo);
        return toHold(entity, sku.getCode(), location.getCode());
    }

    private void pause() {
        try {
            Thread.sleep(PAUSE_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private SkuEntity requireSku(String skuCode) {
        SkuEntity sku = skuMapper.getByCode(skuCode); // SKU-003 换成 sku 表的那一行
        if (sku == null) {
            throw new BusinessException("SKU_NOT_FOUND", "货品不存在：" + skuCode);
        }
        return sku;
    }

    private WarehouseLocationEntity requireLocation(String locationCode) {
        WarehouseLocationEntity location = locationMapper.getByCode(locationCode); // A-01-01 换成库位那一行
        if (location == null) {
            throw new BusinessException("LOCATION_NOT_FOUND", "库位不存在：" + locationCode);
        }
        return location;
    }

    private Hold toHold(HoldEntity entity, String skuCode, String locationCode) {
        Hold hold = new Hold();
        hold.setId(entity.getId());
        hold.setHoldNo(entity.getHoldNo());
        hold.setSkuCode(skuCode);
        hold.setLocationCode(locationCode);
        hold.setQuantity(entity.getQuantity());
        return hold;
    }
}
