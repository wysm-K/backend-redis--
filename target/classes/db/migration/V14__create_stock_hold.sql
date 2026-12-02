-- 预约占库存。一行是一次预留：哪种货，哪个库位，预留几个。
CREATE TABLE stock_hold (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    hold_no VARCHAR(50) NOT NULL COMMENT '单号，插入后写成 HOLD-主键',
    sku_id BIGINT NOT NULL COMMENT '货品',
    location_id BIGINT NOT NULL COMMENT '库位',
    quantity INT NOT NULL COMMENT '预留数量',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_stock_hold_no (hold_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约占库存';
