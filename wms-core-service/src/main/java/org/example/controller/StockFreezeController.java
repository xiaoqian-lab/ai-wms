package org.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.dto.StockFreezeUnfreezeDto;
import org.example.entity.StockFreeze;
import org.example.enums.BaseCode;
import org.example.service.StockFreezeService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;

@Tag(name = "库存冻结管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/stockFreeze")
public class StockFreezeController {
    private final StockFreezeService stockFreezeService;

    @Operation(summary = "分页查询库存冻结记录")
    @GetMapping
    public ApiResponse<PageVo<StockFreeze>> list(StockFreeze filter,
                                                  @RequestParam(defaultValue = "1") long pageNum,
                                                  @RequestParam(defaultValue = "10") long pageSize) {
        Page<StockFreeze> page = stockFreezeService.selectStockFreezeList(new Page<>(pageNum, pageSize), filter);
        return ApiResponse.ok(BaseCode.SUCCESS,
                new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords()));
    }

    @Operation(summary = "查询库存冻结详情")
    @GetMapping("/{freezeId}")
    public ApiResponse<StockFreeze> detail(@PathVariable Long freezeId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockFreezeService.selectStockFreezeByFreezeId(freezeId));
    }

    @Operation(summary = "创建库存冻结记录并冻结可用库存")
    @PostMapping
    public ApiResponse<Integer> create(@RequestBody StockFreeze stockFreeze) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockFreezeService.insertStockFreeze(stockFreeze));
    }

    @Operation(summary = "部分或全部解冻库存")
    @PostMapping("/{freezeId}/unfreeze")
    public ApiResponse<Integer> unfreeze(@PathVariable Long freezeId, @RequestBody StockFreezeUnfreezeDto request) {
        StockFreeze stockFreeze = new StockFreeze();
        stockFreeze.setFreezeId(freezeId);
        stockFreeze.setThisUnfreezeQty(request.thisUnfreezeQty());
        return ApiResponse.ok(BaseCode.SUCCESS, stockFreezeService.unfreezeStockFreeze(stockFreeze));
    }
}
