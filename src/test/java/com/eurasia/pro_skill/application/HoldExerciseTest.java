package com.eurasia.pro_skill.application;

import com.eurasia.pro_skill.common.BusinessException;
import com.eurasia.pro_skill.domain.Hold;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

// 三道现在都失败。HoldService 里的 TODO 补完后通过。Redis 用内存实现，不连 6379。
@SpringBootTest
@ActiveProfiles("test")
class HoldExerciseTest extends RedisPathSupport {

    @Autowired
    private HoldService holdService;

    @BeforeEach
    void setUp() {
        redis.clear();
        prepareStock(10);
    }

    @AfterEach
    void tearDown() {
        jdbcTemplate.update("DELETE FROM stock_hold");
        cleanUp();
    }

    @Test
    @DisplayName("查过一次就进缓存；库被别人改了，再查还是缓存里的旧数")
    void queryUsesCache() {
        assertEquals(10, holdService.quantity(SKU, LOCATION));
        assertEquals("10", redis.get(cacheKey()), "键应是 holdqty:货品主键:库位主键");

        jdbcTemplate.update("UPDATE inventory SET quantity = 7 WHERE sku_id = ? AND location_id = ?", skuIdOf(), locationIdOf());

        assertEquals(10, holdService.quantity(SKU, LOCATION));
    }

    @Test
    @DisplayName("预约提交之后缓存删掉，再查到的是减完的数量")
    void holdEvictsCache() {
        assertEquals(10, holdService.quantity(SKU, LOCATION));
        assertEquals("10", redis.get(cacheKey()));

        holdService.create(null, SKU, LOCATION, 3);

        assertNull(redis.get(cacheKey()), "提交后应 DEL holdqty:货品主键:库位主键");
        assertEquals(7, quantity());
        assertEquals(7, holdService.quantity(SKU, LOCATION));
    }

    @Test
    @DisplayName("格子上只剩 1 个，两个人各预留 1 个，只有一个成功")
    void onlyOneHoldGetsTheLastItem() throws Exception {
        prepareStock(1);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<String> results = new ArrayList<>();
        try {
            List<Callable<String>> tasks = List.of(
                    () -> createOne("person-a"),
                    () -> createOne("person-b"));
            for (Future<String> future : pool.invokeAll(tasks)) {
                results.add(future.get());
            }
        } finally {
            pool.shutdownNow();
        }

        long ok = results.stream().filter(result -> result.startsWith("OK")).count();
        long rejected = results.stream().filter("INSUFFICIENT_STOCK"::equals).count();
        assertEquals(1, ok);
        assertEquals(1, rejected);
        assertEquals(1, holdCount());
        assertEquals(0, quantity());
    }

    @Test
    @DisplayName("同一个 Idempotency-Key 提交两次，只有一行预约")
    void sameKeyInsertsOnce() {
        Hold first = holdService.create("same-key", SKU, LOCATION, 1);
        Hold second = holdService.create("same-key", SKU, LOCATION, 1);

        assertEquals(first.getId(), second.getId());
        assertEquals(1, holdCount());
        assertEquals(9, quantity());
    }

    private String createOne(String key) {
        try {
            Hold hold = holdService.create(key, SKU, LOCATION, 1);
            return "OK:" + hold.getId();
        } catch (BusinessException e) {
            return e.getCode();
        }
    }

    private String cacheKey() {
        return "holdqty:" + skuIdOf() + ":" + locationIdOf();
    }

    private int holdCount() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM stock_hold WHERE sku_id = ? AND location_id = ?",
                Integer.class, skuIdOf(), locationIdOf());
    }
}
