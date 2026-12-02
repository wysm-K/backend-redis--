package com.eurasia.pro_skill.domain;

import lombok.Data;

// 一次预约。返回给页面的 JSON 用这个对象，不直接返回表实体。
@Data
public class Hold {

    private Long id; // stock_hold.id
    private String holdNo; // 单号 HOLD-主键
    private String skuCode; // 货品编码，从 sku 表查出来，表里存的是 sku_id
    private String locationCode; // 库位编码，表里存的是 location_id
    private Integer quantity; // 这次预留了几个
}
