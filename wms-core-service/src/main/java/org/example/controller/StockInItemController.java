package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.entity.StockInItem;
import org.example.enums.BaseCode;
import org.example.service.StockInService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 入库单明细查询接口。明细写操作由入库单服务统一处理。
 */
@Tag(name = "入库单明细")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/stockInItem")
public class StockInItemController {
    private final StockInService stockInService;

    @Operation(summary = "按入库单 ID 查询全部明细")
    @GetMapping("/{stockInId}")
    public ApiResponse<List<StockInItem>> listByStockInId(@PathVariable Long stockInId) {
        return ApiResponse.ok(BaseCode.SUCCESS,
                stockInService.selectStockInByStockInId(stockInId).getItems());
    }
}
