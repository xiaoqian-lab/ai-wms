package org.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.dto.StockInBatchDeleteDto;
import org.example.entity.StockIn;
import org.example.enums.BaseCode;
import org.example.exception.StockInException;
import org.example.service.StockInService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;

@Tag(name = "入库单管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/stockIn")
public class StockInController {
    private final StockInService stockInService;

    @Operation(summary = "分页查询入库单")
    @GetMapping
    public ApiResponse<PageVo<StockIn>> list(StockIn filter,
                                              @RequestParam(defaultValue = "1") long pageNum,
                                              @RequestParam(defaultValue = "10") long pageSize) {
        if (pageNum < 1 || pageSize < 1 || pageSize > 100) {
            throw new StockInException(BaseCode.INVALID_ARGUMENT, "分页参数无效，pageSize必须为1到100");
        }
        if (filter.getCreateTimeStart() != null && filter.getCreateTimeEnd() != null
                && filter.getCreateTimeStart().isAfter(filter.getCreateTimeEnd())) {
            throw new StockInException(BaseCode.INVALID_ARGUMENT, "创建日期起始不能晚于结束日期");
        }
        Page<StockIn> page = stockInService.selectStockInList(new Page<>(pageNum, pageSize), filter);
        return ApiResponse.ok(BaseCode.SUCCESS,
                new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords()));
    }

    @Operation(summary = "查询入库单及全部明细")
    @GetMapping("/{stockInId}")
    public ApiResponse<StockIn> detail(@PathVariable Long stockInId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockInService.selectStockInByStockInId(stockInId));
    }

    @Operation(summary = "新增草稿入库单")
    @PostMapping
    public ApiResponse<Integer> create(@RequestBody StockIn stockIn) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockInService.insertStockIn(stockIn));
    }

    @Operation(summary = "修改草稿入库单")
    @PutMapping("/{stockInId}")
    public ApiResponse<Integer> update(@PathVariable Long stockInId, @RequestBody StockIn stockIn) {
        stockIn.setStockInId(stockInId);
        return ApiResponse.ok(BaseCode.SUCCESS, stockInService.updateStockIn(stockIn));
    }

    @Operation(summary = "删除一张草稿入库单")
    @DeleteMapping("/{stockInId}")
    public ApiResponse<Integer> delete(@PathVariable Long stockInId) {
        return ApiResponse.ok(BaseCode.SUCCESS,
                stockInService.deleteStockInByStockInIds(new Long[]{stockInId}));
    }

    @Operation(summary = "批量删除草稿入库单")
    @DeleteMapping("/batch")
    public ApiResponse<Integer> deleteBatch(@RequestBody StockInBatchDeleteDto request) {
        return ApiResponse.ok(BaseCode.SUCCESS,
                stockInService.deleteStockInByStockInIds(request.stockInIds()));
    }

    @Operation(summary = "提交入库单审核")
    @PostMapping("/{stockInId}/submit")
    public ApiResponse<Integer> submit(@PathVariable Long stockInId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockInService.submitStockIn(stockInId));
    }

    @Operation(summary = "审核通过入库单")
    @PostMapping("/{stockInId}/approve")
    public ApiResponse<Integer> approve(@PathVariable Long stockInId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockInService.approveStockIn(stockInId));
    }

    @Operation(summary = "驳回入库单")
    @PostMapping("/{stockInId}/reject")
    public ApiResponse<Integer> reject(@PathVariable Long stockInId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockInService.rejectStockIn(stockInId));
    }

    @Operation(summary = "取消入库单")
    @PostMapping("/{stockInId}/cancel")
    public ApiResponse<Integer> cancel(@PathVariable Long stockInId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockInService.cancelStockIn(stockInId));
    }

    @Operation(summary = "执行入库并更新实时库存")
    @PostMapping("/{stockInId}/execute")
    public ApiResponse<Integer> execute(@PathVariable Long stockInId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockInService.executeStockIn(stockInId));
    }
}
