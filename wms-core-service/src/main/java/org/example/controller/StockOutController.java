package org.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.dto.StockOutBatchDeleteDto;
import org.example.entity.StockOut;
import org.example.enums.BaseCode;
import org.example.exception.StockOutException;
import org.example.service.StockOutService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;

@Tag(name = "出库单管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/stockOut")
public class StockOutController {
    private final StockOutService stockOutService;

    @Operation(summary = "分页查询出库单")
    @GetMapping
    public ApiResponse<PageVo<StockOut>> list(StockOut filter,
                                              @RequestParam(defaultValue = "1") long pageNum,
                                              @RequestParam(defaultValue = "10") long pageSize) {
        if (pageNum < 1 || pageSize < 1 || pageSize > 100) {
            throw new StockOutException(BaseCode.INVALID_ARGUMENT, "分页参数无效，pageSize必须为1到100");
        }
        if (filter.getCreateTimeStart() != null && filter.getCreateTimeEnd() != null
                && filter.getCreateTimeStart().isAfter(filter.getCreateTimeEnd())) {
            throw new StockOutException(BaseCode.INVALID_ARGUMENT, "创建日期起始不能晚于结束日期");
        }
        Page<StockOut> page = stockOutService.selectStockOutList(new Page<>(pageNum, pageSize), filter);
        return ApiResponse.ok(BaseCode.SUCCESS,
                new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords()));
    }

    @Operation(summary = "查询出库单及全部明细")
    @GetMapping("/{stockOutId}")
    public ApiResponse<StockOut> detail(@PathVariable Long stockOutId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockOutService.selectStockOutByStockOutId(stockOutId));
    }

    @Operation(summary = "新增草稿出库单")
    @PostMapping
    public ApiResponse<Integer> create(@RequestBody StockOut stockOut) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockOutService.insertStockOut(stockOut));
    }

    @Operation(summary = "修改草稿出库单")
    @PutMapping("/{stockOutId}")
    public ApiResponse<Integer> update(@PathVariable Long stockOutId, @RequestBody StockOut stockOut) {
        stockOut.setStockOutId(stockOutId);
        return ApiResponse.ok(BaseCode.SUCCESS, stockOutService.updateStockOut(stockOut));
    }

    @Operation(summary = "删除一张草稿出库单")
    @DeleteMapping("/{stockOutId}")
    public ApiResponse<Integer> delete(@PathVariable Long stockOutId) {
        return ApiResponse.ok(BaseCode.SUCCESS,
                stockOutService.deleteStockOutByStockOutIds(new Long[]{stockOutId}));
    }

    @Operation(summary = "批量删除草稿出库单")
    @DeleteMapping("/batch")
    public ApiResponse<Integer> deleteBatch(@RequestBody StockOutBatchDeleteDto request) {
        return ApiResponse.ok(BaseCode.SUCCESS,
                stockOutService.deleteStockOutByStockOutIds(request.stockOutIds()));
    }

    @Operation(summary = "提交出库单审核")
    @PostMapping("/{stockOutId}/submit")
    public ApiResponse<Integer> submit(@PathVariable Long stockOutId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockOutService.submitStockOut(stockOutId));
    }

    @Operation(summary = "审核通过出库单")
    @PostMapping("/{stockOutId}/audit")
    public ApiResponse<Integer> approve(@PathVariable Long stockOutId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockOutService.auditStockOut(stockOutId));
    }

    @Operation(summary = "驳回出库单")
    @PostMapping("/{stockOutId}/reject")
    public ApiResponse<Integer> reject(@PathVariable Long stockOutId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockOutService.rejectStockOut(stockOutId));
    }

    @Operation(summary = "取消出库单")
    @PostMapping("/{stockOutId}/cancel")
    public ApiResponse<Integer> cancel(@PathVariable Long stockOutId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockOutService.cancelStockOut(stockOutId));
    }

    @Operation(summary = "执行出库并更新实时库存")
    @PostMapping("/{stockOutId}/execute")
    public ApiResponse<Integer> execute(@PathVariable Long stockOutId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockOutService.executeStockOut(stockOutId));
    }
}
