package com.eurasia.pro_skill.entity;

import lombok.Data;

import java.time.LocalDateTime;

// 对应 stock_hold 表的一行。
@Data
public class HoldEntity {

    private Long id; // 列 id
    private String holdNo; // 列 hold_no，插入后写成 HOLD-主键
    private Long skuId; // 列 sku_id
    private Long locationId; // 列 location_id
    private Integer quantity; // 列 quantity
    private LocalDateTime createdAt; // 列 created_at
}
