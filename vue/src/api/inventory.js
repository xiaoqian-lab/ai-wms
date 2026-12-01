import request from '@/utils/request'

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
