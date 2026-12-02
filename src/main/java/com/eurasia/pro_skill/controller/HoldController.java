package com.eurasia.pro_skill.controller;

import com.eurasia.pro_skill.application.HoldService;
import com.eurasia.pro_skill.controller.request.HoldRequest;
import com.eurasia.pro_skill.domain.Hold;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

// 预约占库存。不写 SQL，把请求头和字段交给 HoldService。
@Tag(name = "预约", description = "查可预留数量，提交预约")
@RestController
@RequestMapping("/holds")
@RequiredArgsConstructor
public class HoldController {

    private final HoldService holdService;

    @Operation(summary = "查一个格子还能预留多少")
    @GetMapping("/quantity") // GET /holds/quantity?skuCode=SKU-003&locationCode=A-01-01
    public Map<String, Object> quantity(@RequestParam String skuCode, @RequestParam String locationCode) {
        // 两个编码来自问号后面。返回的 int 可能来自缓存 holdqty:货品:库位
        int quantity = holdService.quantity(skuCode, locationCode);
        return Map.of("skuCode", skuCode, "locationCode", locationCode, "quantity", quantity);
    }

    @Operation(summary = "提交一次预约")
    @PostMapping // POST /holds，请求体是货品、库位、数量
    public Hold create(@RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
                       @Valid @RequestBody HoldRequest request) {
        // idempotencyKey 来自请求头，三个字段来自 JSON
        return holdService.create(idempotencyKey, request.getSkuCode(), request.getLocationCode(), request.getQuantity());
    }

    @Operation(summary = "预约列表")
    @GetMapping // GET /holds，直接查 stock_hold
    public List<Hold> list() {
        return holdService.list();
    }
}
