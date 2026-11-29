import request from '@/utils/request'

const url = '/wms/goodsCategory'

export function listGoodsCategories(params) {
    return request({ url, method: 'get', params })
}

export function selectGoodsCategoryById(categoryId) {
    return request({ url: `${url}/${categoryId}`, method: 'get' })
}

export function insertGoodsCategory(data) {
    return request({ url, method: 'post', data })
}

export function updateGoodsCategory(data) {
    return request({ url: `${url}/${data.categoryId}`, method: 'put', data })
}

export function deleteGoodsCategoryById(categoryId) {
    return request({ url: `${url}/${categoryId}`, method: 'delete' })
}

export function deleteGoodsCategories(categoryIds) {
    return request({ url: `${url}/batch`, method: 'delete', data: { categoryIds } })
}
