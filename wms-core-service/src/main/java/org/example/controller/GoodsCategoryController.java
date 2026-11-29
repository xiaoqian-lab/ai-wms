package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.dto.GoodsCategoryBatchDeleteDto;
import org.example.entity.GoodsCategory;
import org.example.enums.BaseCode;
import org.example.service.GoodsCategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商品分类管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/goodsCategory")
public class GoodsCategoryController {

    private final GoodsCategoryService goodsCategoryService;

    @Operation(summary = "查询商品分类列表", description = "支持分类ID、父分类ID精确筛选和分类名称模糊筛选，按排序值和分类ID升序返回")
    @GetMapping
    public ApiResponse<List<GoodsCategory>> listGoodsCategories(GoodsCategory category) {
        return ApiResponse.ok(BaseCode.SUCCESS, goodsCategoryService.listGoodsCategories(category));
    }

    @Operation(summary = "查询商品分类详情")
    @GetMapping("/{categoryId}")
    public ApiResponse<GoodsCategory> selectGoodsCategoryById(@PathVariable("categoryId") Long categoryId) {
        return ApiResponse.ok(BaseCode.SUCCESS, goodsCategoryService.selectGoodsCategoryById(categoryId));
    }

    @Operation(summary = "新增商品分类", description = "未传父分类ID时默认为0，同一父级下分类名称不能重复")
    @PostMapping
    public ApiResponse<GoodsCategory> insertGoodsCategory(@RequestBody GoodsCategory category) {
        return ApiResponse.ok(BaseCode.SUCCESS, goodsCategoryService.insertGoodsCategory(category));
    }

    @Operation(summary = "修改商品分类", description = "父分类不能为自身或子分类，同一父级下分类名称不能重复")
    @PutMapping("/{categoryId}")
    public ApiResponse<GoodsCategory> updateGoodsCategory(@PathVariable("categoryId") Long categoryId,
                                                         @RequestBody GoodsCategory category) {
        return ApiResponse.ok(BaseCode.SUCCESS, goodsCategoryService.updateGoodsCategory(categoryId, category));
    }

    @Operation(summary = "删除商品分类", description = "存在子分类时禁止删除")
    @DeleteMapping("/{categoryId}")
    public ApiResponse<Void> deleteGoodsCategory(@PathVariable("categoryId") Long categoryId) {
        goodsCategoryService.deleteGoodsCategory(new Long[]{categoryId});
        return ApiResponse.ok(BaseCode.SUCCESS, null);
    }

    @Operation(summary = "批量删除商品分类", description = "任一分类不存在或存在子分类时，整批不删除")
    @DeleteMapping("/batch")
    public ApiResponse<Void> deleteGoodsCategories(@RequestBody GoodsCategoryBatchDeleteDto request) {
        goodsCategoryService.deleteGoodsCategory(request.getCategoryIds());
        return ApiResponse.ok(BaseCode.SUCCESS, null);
    }
}
