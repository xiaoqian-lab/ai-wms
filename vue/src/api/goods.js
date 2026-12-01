import request from '@/utils/request'

// 查询商品列表
export function listGoods(params) {
    return request({
        url: '/wms/goods',
        method: 'get',
        params: params,
    })
}

// 查询商品详情
export function selectGoodsById(goodsId) {
    return request({
        url: '/wms/goods/' + goodsId,
        method: 'get',
    })
}

// 新增商品
export function insertGoods(data) {
    return request({
        url: '/wms/goods',
        method: 'post',
        data: data,
    })
}

// 修改商品
export function updateGoods(data) {
    return request({
        url: '/wms/goods/' + data.goodsId,
        method: 'put',
        data: data,
    })
}

// 单条与批量删除共用，后端@PathVariable Long[] id接收逗号分隔ID。
export function deleteGoods(ids) {
    const values = Array.isArray(ids) ? ids : [ids]
    return request({
        url: '/wms/goods/' + values.join(','),
        method: 'delete',
    })
}

// 导出商品 Excel 表，返回文件 Blob
export function exportGoods(params) {
    return request({
        url: '/wms/goods/export',
        method: 'get',
        params: params,
        responseType: 'blob',
    })
}

// 下载商品导入模板
export function downloadGoodsTemplate() {
    return request({
        url: '/wms/goods/importTemplate',
        method: 'get',
        responseType: 'blob',
    })
}

// 导入商品文件，浏览器自动设置 multipart boundary。
export function importGoods(file) {
    const data = new FormData()
    data.append('file', file)
    return request({
        url: '/wms/goods/import',
        method: 'post',
        data: data,
    })
}
