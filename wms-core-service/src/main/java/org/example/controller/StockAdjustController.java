package org.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.dto.StockAdjustBatchDeleteDto;
import org.example.entity.StockAdjust;
import org.example.enums.BaseCode;
import org.example.service.StockAdjustService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;

@Tag(name = "库存调整单管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/stockAdjust")
public class StockAdjustController {
    private final StockAdjustService stockAdjustService;

    @Operation(summary = "分页查询库存调整单")
    @GetMapping
    public ApiResponse<PageVo<StockAdjust>> list(StockAdjust filter,
                                                  @RequestParam(defaultValue = "1") long pageNum,
                                                  @RequestParam(defaultValue = "10") long pageSize) {
        Page<StockAdjust> page = stockAdjustService.selectStockAdjustList(new Page<>(pageNum, pageSize), filter);
        return ApiResponse.ok(BaseCode.SUCCESS,
                new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords()));
    }

    @Operation(summary = "查询库存调整单详情")
    @GetMapping("/{adjustId}")
    public ApiResponse<StockAdjust> detail(@PathVariable Long adjustId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockAdjustService.selectStockAdjustByAdjustId(adjustId));
    }

    @Operation(summary = "新增草稿库存调整单")
    @PostMapping
    public ApiResponse<Integer> create(@RequestBody StockAdjust stockAdjust) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockAdjustService.insertStockAdjust(stockAdjust));
    }

    @Operation(summary = "修改草稿库存调整单")
    @PutMapping("/{adjustId}")
    public ApiResponse<Integer> update(@PathVariable Long adjustId, @RequestBody StockAdjust stockAdjust) {
        stockAdjust.setAdjustId(adjustId);
        return ApiResponse.ok(BaseCode.SUCCESS, stockAdjustService.updateStockAdjust(stockAdjust));
    }

    @Operation(summary = "删除一张草稿库存调整单")
    @DeleteMapping("/{adjustId}")
    public ApiResponse<Integer> delete(@PathVariable Long adjustId) {
        return ApiResponse.ok(BaseCode.SUCCESS,
                stockAdjustService.deleteStockAdjustByAdjustIds(new Long[]{adjustId}));
    }

    @Operation(summary = "批量删除草稿库存调整单")
    @DeleteMapping("/batch")
    public ApiResponse<Integer> deleteBatch(@RequestBody StockAdjustBatchDeleteDto request) {
        return ApiResponse.ok(BaseCode.SUCCESS,
                stockAdjustService.deleteStockAdjustByAdjustIds(request.adjustIds()));
    }

    @Operation(summary = "提交库存调整单审核")
    @PostMapping("/{adjustId}/submit")
    public ApiResponse<Integer> submit(@PathVariable Long adjustId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockAdjustService.submitStockAdjust(adjustId));
    }

    @Operation(summary = "审核通过库存调整单")
    @PostMapping("/{adjustId}/audit")
    public ApiResponse<Integer> audit(@PathVariable Long adjustId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockAdjustService.auditStockAdjust(adjustId));
    }

    @Operation(summary = "驳回库存调整单")
    @PostMapping("/{adjustId}/reject")
    public ApiResponse<Integer> reject(@PathVariable Long adjustId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockAdjustService.rejectStockAdjust(adjustId));
    }

    @Operation(summary = "取消库存调整单")
    @PostMapping("/{adjustId}/cancel")
    public ApiResponse<Integer> cancel(@PathVariable Long adjustId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockAdjustService.cancelStockAdjust(adjustId));
    }

    @Operation(summary = "执行库存调整并更新实时库存")
    @PostMapping("/{adjustId}/execute")
    public ApiResponse<Integer> execute(@PathVariable Long adjustId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockAdjustService.executeStockAdjust(adjustId));
    }
}
