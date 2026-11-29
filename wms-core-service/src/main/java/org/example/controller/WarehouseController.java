package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.entity.Warehouse;
import org.example.enums.BaseCode;
import org.example.service.WarehouseService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "仓库管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/warehouse")
public class WarehouseController {
    private final WarehouseService warehouseService;
    @Operation(summary = "查询列表")
    @GetMapping
    public ApiResponse<PageVo<Warehouse>> page(Warehouse filter, @RequestParam(defaultValue="1") int pageNum, @RequestParam(defaultValue="10") int pageSize) {
        return ApiResponse.ok(BaseCode.SUCCESS, warehouseService.pageWarehouses(filter, pageNum, pageSize));
    }
    @GetMapping("/list")
    public ApiResponse<List<Warehouse>> list(Warehouse filter) { return ApiResponse.ok(BaseCode.SUCCESS, warehouseService.listWarehouses(filter)); }
    @GetMapping("/all")
    public ApiResponse<List<Warehouse>> all() { return ApiResponse.ok(BaseCode.SUCCESS, warehouseService.listAllWarehouses()); }
    @GetMapping("/tree")
    public ApiResponse<List<Warehouse>> tree() { return ApiResponse.ok(BaseCode.SUCCESS, warehouseService.warehouseTree()); }
    @GetMapping("/{warehouseId}")
    public ApiResponse<Warehouse> detail(@PathVariable Long warehouseId) { return ApiResponse.ok(BaseCode.SUCCESS, warehouseService.selectWarehouseById(warehouseId)); }
    @PostMapping
    public ApiResponse<Warehouse> create(@RequestBody Warehouse input) { return ApiResponse.ok(BaseCode.SUCCESS, warehouseService.insertWarehouse(input)); }
    @PutMapping("/{warehouseId}")
    public ApiResponse<Warehouse> update(@PathVariable Long warehouseId, @RequestBody Warehouse input) { return ApiResponse.ok(BaseCode.SUCCESS, warehouseService.updateWarehouse(warehouseId, input)); }
    @DeleteMapping("/{warehouseId}")
    public ApiResponse<Void> delete(@PathVariable Long[] warehouseId) { warehouseService.deleteWarehouse(warehouseId); return ApiResponse.ok(BaseCode.SUCCESS, null); }
}
