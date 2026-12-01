import request from '@/utils/request'

// 分页查询移库单
export function listStockMove(params) {
    return request({ url: '/wms/stockMove', method: 'get', params: params })
}

// 查询移库单详情
export function selectStockMoveById(moveId) {
    return request({ url: '/wms/stockMove/' + moveId, method: 'get' })
}

// 新增待移库单
export function insertStockMove(data) {
    return request({ url: '/wms/stockMove', method: 'post', data: data })
}

// 修改待移库单
export function updateStockMove(data) {
    return request({ url: '/wms/stockMove/' + data.moveId, method: 'put', data: data })
}

// 删除单张待移库单
export function deleteStockMoveById(moveId) {
    return request({ url: '/wms/stockMove/' + moveId, method: 'delete' })
}

// 批量删除待移库单
export function deleteStockMoves(moveIds) {
    return request({ url: '/wms/stockMove/batch', method: 'delete', data: { moveIds: moveIds } })
}

// 取消待移库单
export function cancelStockMove(moveId) {
    return request({ url: '/wms/stockMove/' + moveId + '/cancel', method: 'post' })
}

// 执行移库
export function executeStockMove(moveId) {
    return request({ url: '/wms/stockMove/' + moveId + '/execute', method: 'post' })
}
