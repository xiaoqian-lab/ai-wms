import request from '@/utils/request'

// 多条件分页查询实时库存列表
export function selectInventoryList(params) {
    return request({
        url: '/wms/inventory',
        method: 'get',
        params: params,
    })
}

// 多条件分页查询库存流水列表
export function selectLogList(params) {
    return request({
        url: '/wms/inventory/logs',
        method: 'get',
        params: params,
    })
}

// 查询商品在各仓库、库位与批次的库存分布
export function selectInventoryListByGoodsId(goodsId) {
    return request({
        url: '/wms/inventory/goods/' + goodsId,
        method: 'get',
    })
}

// 按商品汇总在库和可用数量
export function selectInventorySumByGoodsIds(goodsIds) {
    return request({
        url: '/wms/inventory/sums',
        method: 'get',
        params: { goodsIds: goodsIds.join(',') },
    })
}

// 分页查询商品库存流水
export function selectLogListByGoodsId(goodsId, params) {
    return request({
        url: '/wms/inventory/goods/' + goodsId + '/logs',
        method: 'get',
        params: params,
    })
}
