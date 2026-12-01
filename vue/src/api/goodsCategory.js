import request from '@/utils/request'

// 查询商品分类列表
export function listGoodsCategories(params) {
    return request({
        url: '/wms/goodsCategory',
        method: 'get',
        params: params,
    })
}

// 查询商品分类详情
export function selectGoodsCategoryById(categoryId) {
    return request({
        url: '/wms/goodsCategory/' + categoryId,
        method: 'get',
    })
}

// 新增商品分类
export function insertGoodsCategory(data) {
    return request({
        url: '/wms/goodsCategory',
        method: 'post',
        data: data,
    })
}

// 修改商品分类
export function updateGoodsCategory(data) {
    return request({
        url: '/wms/goodsCategory/' + data.categoryId,
        method: 'put',
        data: data,
    })
}

// 删除单个商品分类
export function deleteGoodsCategoryById(categoryId) {
    return request({
        url: '/wms/goodsCategory/' + categoryId,
        method: 'delete',
    })
}

// 批量删除商品分类
export function deleteGoodsCategories(categoryIds) {
    return request({
        url: '/wms/goodsCategory/batch',
        method: 'delete',
        data: { categoryIds: categoryIds },
    })
}
