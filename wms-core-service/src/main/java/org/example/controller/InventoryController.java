package org.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.entity.Inventory;
import org.example.entity.InventoryLog;
import org.example.entity.StockWarning;
import org.example.enums.BaseCode;
import org.example.service.InventoryService;
import org.example.vo.InventorySumVo;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "实时库存")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    @Operation(summary = "多条件分页查询实时库存")
    @GetMapping
    public ApiResponse<PageVo<Inventory>> list(Inventory filter,
                                                @RequestParam(defaultValue = "1") long pageNum,
                                                @RequestParam(defaultValue = "10") long pageSize) {
        Page<Inventory> page = inventoryService.selectInventoryList(new Page<>(pageNum, pageSize), filter);
        return ApiResponse.ok(BaseCode.SUCCESS,
                new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords()));
    }

    @Operation(summary = "多条件分页查询库存流水")
    @GetMapping("/logs")
    public ApiResponse<PageVo<InventoryLog>> listLogs(InventoryLog filter,
                                                       @RequestParam(defaultValue = "1") long pageNum,
                                                       @RequestParam(defaultValue = "10") long pageSize) {
        Page<InventoryLog> page = inventoryService.selectLogList(new Page<>(pageNum, pageSize), filter);
        return ApiResponse.ok(BaseCode.SUCCESS,
                new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords()));
    }

    @Operation(summary = "按类型和商品关键词分页查询库存预警")
    @GetMapping("/warnings")
    public ApiResponse<PageVo<StockWarning>> listWarnings(StockWarning filter,
                                                           @RequestParam(defaultValue = "1") long pageNum,
                                                           @RequestParam(defaultValue = "10") long pageSize) {
        Page<StockWarning> page = inventoryService.selectStockWarning(new Page<>(pageNum, pageSize), filter);
        return ApiResponse.ok(BaseCode.SUCCESS,
                new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords()));
    }

    @Operation(summary = "查询商品的库存分布")
    @GetMapping("/goods/{goodsId}")
    public ApiResponse<List<Inventory>> byGoods(@PathVariable Long goodsId) {
        return ApiResponse.ok(BaseCode.SUCCESS, inventoryService.selectInventoryListByGoodsId(goodsId));
    }

    @Operation(summary = "按商品汇总在库和可用数量")
    @GetMapping("/sums")
    public ApiResponse<List<InventorySumVo>> sums(@RequestParam(required = false) List<Long> goodsIds) {
        return ApiResponse.ok(BaseCode.SUCCESS,
                inventoryService.selectInventorySumByGoodsIds(goodsIds == null ? List.of() : goodsIds));
    }

    @Operation(summary = "分页查询商品库存流水")
    @GetMapping("/goods/{goodsId}/logs")
    public ApiResponse<PageVo<InventoryLog>> logs(@PathVariable Long goodsId,
                                                   @RequestParam(defaultValue = "1") long pageNum,
                                                   @RequestParam(defaultValue = "10") long pageSize) {
        Page<InventoryLog> page = inventoryService.selectLogListByGoodsId(new Page<>(pageNum, pageSize), goodsId);
        return ApiResponse.ok(BaseCode.SUCCESS,
                new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords()));
    }
}
