package org.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.dto.StockCheckBatchDeleteDto;
import org.example.entity.StockCheck;
import org.example.enums.BaseCode;
import org.example.service.StockCheckService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;

@Tag(name = "盘点单管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/stockCheck")
public class StockCheckController {
    private final StockCheckService stockCheckService;

    @Operation(summary = "分页查询盘点单")
    @GetMapping
    public ApiResponse<PageVo<StockCheck>> list(StockCheck filter,
                                                 @RequestParam(defaultValue = "1") long pageNum,
                                                 @RequestParam(defaultValue = "10") long pageSize) {
        Page<StockCheck> page = stockCheckService.selectStockCheckList(new Page<>(pageNum, pageSize), filter);
        return ApiResponse.ok(BaseCode.SUCCESS,
                new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords()));
    }

    @Operation(summary = "查询盘点单及全部明细")
    @GetMapping("/{checkId}")
    public ApiResponse<StockCheck> detail(@PathVariable Long checkId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockCheckService.selectStockCheckByCheckId(checkId));
    }

    @Operation(summary = "创建盘点单并生成库存快照")
    @PostMapping
    public ApiResponse<Integer> create(@RequestBody StockCheck stockCheck) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockCheckService.insertStockCheck(stockCheck));
    }

    @Operation(summary = "开始盘点")
    @PostMapping("/{checkId}/start")
    public ApiResponse<Integer> start(@PathVariable Long checkId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockCheckService.startCheck(checkId));
    }

    @Operation(summary = "保存实盘明细")
    @PutMapping("/{checkId}/items")
    public ApiResponse<Integer> saveItems(@PathVariable Long checkId, @RequestBody StockCheck stockCheck) {
        stockCheck.setCheckId(checkId);
        return ApiResponse.ok(BaseCode.SUCCESS, stockCheckService.saveCheckItems(stockCheck));
    }

    @Operation(summary = "提交盘点审核")
    @PostMapping("/{checkId}/submit")
    public ApiResponse<Integer> submit(@PathVariable Long checkId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockCheckService.submitCheck(checkId));
    }

    @Operation(summary = "审核盘点并按差异调账")
    @PostMapping("/{checkId}/audit")
    public ApiResponse<Integer> audit(@PathVariable Long checkId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockCheckService.auditCheck(checkId));
    }

    @Operation(summary = "驳回盘点")
    @PostMapping("/{checkId}/reject")
    public ApiResponse<Integer> reject(@PathVariable Long checkId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockCheckService.rejectCheck(checkId));
    }

    @Operation(summary = "取消盘点")
    @PostMapping("/{checkId}/cancel")
    public ApiResponse<Integer> cancel(@PathVariable Long checkId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockCheckService.cancelCheck(checkId));
    }

    @Operation(summary = "删除一张待盘点单")
    @DeleteMapping("/{checkId}")
    public ApiResponse<Integer> delete(@PathVariable Long checkId) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockCheckService.deleteStockCheckByCheckIds(new Long[]{checkId}));
    }

    @Operation(summary = "批量删除待盘点单")
    @DeleteMapping("/batch")
    public ApiResponse<Integer> deleteBatch(@RequestBody StockCheckBatchDeleteDto request) {
        return ApiResponse.ok(BaseCode.SUCCESS, stockCheckService.deleteStockCheckByCheckIds(request.checkIds()));
    }
}
