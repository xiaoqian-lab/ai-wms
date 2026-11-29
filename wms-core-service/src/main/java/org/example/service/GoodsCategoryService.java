package org.example.service;

import org.example.entity.GoodsCategory;

import java.util.List;

public interface GoodsCategoryService {

    /**
     * 查询商品分类列表
     *
     * @param category 分类筛选条件
     * @return 商品分类列表
     */
    List<GoodsCategory> listGoodsCategories(GoodsCategory category);

    /**
     * 根据商品分类ID查询商品分类信息
     *
     * @param id 分类ID
     * @return 商品分类信息
     */
    GoodsCategory selectGoodsCategoryById(Long id);

    /**
     * 新增商品分类
     *
     * @param category 商品分类信息
     * @return 新增后的商品分类
     */
    GoodsCategory insertGoodsCategory(GoodsCategory category);

    /**
     * 修改商品分类
     *
     * @param id 分类ID
     * @param category 商品分类信息
     * @return 修改后的商品分类
     */
    GoodsCategory updateGoodsCategory(Long id, GoodsCategory category);

    /**
     * 批量删除商品分类（任一分类存在子分类时，整批禁止删除）
     *
     * @param ids 分类ID数组
     */
    void deleteGoodsCategory(Long[] ids);
}

