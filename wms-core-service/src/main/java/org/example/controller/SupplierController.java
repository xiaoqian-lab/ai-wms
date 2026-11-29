package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.entity.Supplier;
import org.example.enums.BaseCode;
import org.example.service.SupplierService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;

@Tag(name = "供应商管理", description = "供应商信息查询相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/supplier")
public class SupplierController {

    private final SupplierService supplierService;

    /**
     * 查询供应商列表
     */
    @Operation(summary = "查询供应商列表", description = "支持按供应商编码、名称等字段模糊筛选，条件 AND 组合，分页返回")
    @GetMapping
    public ApiResponse<PageVo<Supplier>> listSuppliers(
            Supplier supplier,
            @RequestParam(name = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") int pageSize) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                supplierService.listSuppliers(supplier, pageNum, pageSize));
    }

    /**
     * 根据供应商Id查询供应商信息
     */
    @Operation(summary = "根据供应商ID查询供应商信息")
    @GetMapping("/{supplierId}")
    public ApiResponse<Supplier> selectSupplierById(@PathVariable("supplierId") Long supplierId) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                supplierService.selectSupplierById(supplierId));
    }

    /**
     * 新增供应商
     */
    @Operation(summary = "新增供应商", description = "创建供应商，供应商编码需唯一")
    @PostMapping
    public ApiResponse<Supplier> insertSupplier(@RequestBody Supplier supplier) {
        return ApiResponse.ok(BaseCode.SUCCESS.getCode(), BaseCode.SUCCESS.getMsg(),
                supplierService.insertSupplier(supplier));
    }

}
