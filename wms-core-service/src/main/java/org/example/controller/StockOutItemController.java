package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.entity.StockOutItem;
import org.example.enums.BaseCode;
import org.example.service.StockOutService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 出库单明细查询接口。明细写操作由出库单服务统一处理。
 */
@Tag(name = "出库单明细")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/stockOutItem")
public class StockOutItemController {
    private final StockOutService stockOutService;

    @Operation(summary = "按出库单 ID 查询全部明细")
    @GetMapping("/{stockOutId}")
    public ApiResponse<List<StockOutItem>> listByStockOutId(@PathVariable Long stockOutId) {
        return ApiResponse.ok(BaseCode.SUCCESS,
                stockOutService.selectStockOutByStockOutId(stockOutId).getItems());
    }
}
