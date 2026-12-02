import request from '@/utils/request'

// 多条件分页查询库存冻结记录
export function listStockFreeze(params) {
    return request({ url: '/wms/stockFreeze', method: 'get', params: params })
}

// 查询库存冻结记录详情
export function selectStockFreezeById(freezeId) {
    return request({ url: '/wms/stockFreeze/' + freezeId, method: 'get' })
}

// 创建库存冻结记录并冻结可用库存
export function insertStockFreeze(data) {
    return request({ url: '/wms/stockFreeze', method: 'post', data: data })
}

// 按本次解冻数量部分或全部解冻库存
export function unfreezeStockFreeze(freezeId, thisUnfreezeQty) {
    return request({
        url: '/wms/stockFreeze/' + freezeId + '/unfreeze',
        method: 'post',
        data: { thisUnfreezeQty: thisUnfreezeQty },
    })
}
