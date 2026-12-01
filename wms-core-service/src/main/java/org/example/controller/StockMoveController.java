package org.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.dto.StockMoveBatchDeleteDto;
import org.example.entity.StockMove;
import org.example.enums.BaseCode;
import org.example.service.StockMoveService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;

@Tag(name = "移库单管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/stockMove")
public class StockMoveController {
    private final StockMoveService stockMoveService;

    @Operation(summary = "分页查询移库单")
    @GetMapping
    public ApiResponse<PageVo<StockMove>> list(StockMove filter,
                                                @RequestParam(defaultValue = "1") long pageNum,
                                                @RequestParam(defaultValue = "10") long pageSize) {
        Page<StockMove> page = stockMoveService.selectStockMoveList(new Page<>(pageNum, pageSize), filter);
        return ApiResponse.ok(BaseCode.SUCCESS,
                new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords()));
    }

    @Operation(summary = "查询移库单详情")
    @GetMapping("/{moveId}")
    public ApiResponse<StockMove> detail(@PathVariable Long moveId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockMoveService.selectStockMoveByMoveId(moveId));
    }

    @Operation(summary = "新增待移库单")
    @PostMapping
    public ApiResponse<Integer> create(@RequestBody StockMove stockMove) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockMoveService.insertStockMove(stockMove));
    }

    @Operation(summary = "修改待移库单")
    @PutMapping("/{moveId}")
    public ApiResponse<Integer> update(@PathVariable Long moveId, @RequestBody StockMove stockMove) {
        stockMove.setMoveId(moveId);
        return ApiResponse.ok(BaseCode.SUCCESS, stockMoveService.updateStockMove(stockMove));
    }

    @Operation(summary = "删除一张待移库单")
    @DeleteMapping("/{moveId}")
    public ApiResponse<Integer> delete(@PathVariable Long moveId) {
        return ApiResponse.ok(BaseCode.SUCCESS,
                stockMoveService.deleteStockMoveByMoveIds(new Long[]{moveId}));
    }

    @Operation(summary = "批量删除待移库单")
    @DeleteMapping("/batch")
    public ApiResponse<Integer> deleteBatch(@RequestBody StockMoveBatchDeleteDto request) {
        return ApiResponse.ok(BaseCode.SUCCESS,
                stockMoveService.deleteStockMoveByMoveIds(request.moveIds()));
    }

    @Operation(summary = "取消待移库单")
    @PostMapping("/{moveId}/cancel")
    public ApiResponse<Integer> cancel(@PathVariable Long moveId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockMoveService.cancelStockMove(moveId));
    }

    @Operation(summary = "执行移库并更新实时库存")
    @PostMapping("/{moveId}/execute")
    public ApiResponse<Integer> execute(@PathVariable Long moveId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockMoveService.executeStockMove(moveId));
    }
}
