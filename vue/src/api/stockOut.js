import request from '@/utils/request'

// 查询出库单列表
export function listStockOut(params) {
    return request({
        url: '/wms/stockOut',
        method: 'get',
        params: params,
    })
}

// 查询出库单及明细
export function selectStockOutById(stockOutId) {
    return request({
        url: '/wms/stockOut/' + stockOutId,
        method: 'get',
    })
}

// 新增草稿出库单
export function insertStockOut(data) {
    return request({
        url: '/wms/stockOut',
        method: 'post',
        data: data,
    })
}

// 修改草稿出库单
export function updateStockOut(data) {
    return request({
        url: '/wms/stockOut/' + data.stockOutId,
        method: 'put',
        data: data,
    })
}

// 删除单张草稿出库单
export function deleteStockOutById(stockOutId) {
    return request({
        url: '/wms/stockOut/' + stockOutId,
        method: 'delete',
    })
}

// 批量删除草稿出库单
export function deleteStockOuts(stockOutIds) {
    return request({
        url: '/wms/stockOut/batch',
        method: 'delete',
        data: { stockOutIds: stockOutIds },
    })
}

// 草稿提交审核
export function submitStockOut(stockOutId) {
    return request({
        url: '/wms/stockOut/' + stockOutId + '/submit',
        method: 'post',
    })
}

// 审核通过
export function auditStockOut(stockOutId) {
    return request({
        url: '/wms/stockOut/' + stockOutId + '/audit',
        method: 'post',
    })
}

// 驳回审核
export function rejectStockOut(stockOutId) {
    return request({
        url: '/wms/stockOut/' + stockOutId + '/reject',
        method: 'post',
    })
}

// 取消出库单
export function cancelStockOut(stockOutId) {
    return request({
        url: '/wms/stockOut/' + stockOutId + '/cancel',
        method: 'post',
    })
}

// 执行出库
export function executeStockOut(stockOutId) {
    return request({
        url: '/wms/stockOut/' + stockOutId + '/execute',
        method: 'post',
    })
}
