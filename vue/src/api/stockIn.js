import request from '@/utils/request'

// 查询入库单列表
export function listStockIn(params) {
    return request({
        url: '/wms/stockIn',
        method: 'get',
        params: params,
    })
}

// 查询入库单及明细
export function selectStockInById(stockInId) {
    return request({
        url: '/wms/stockIn/' + stockInId,
        method: 'get',
    })
}

// 新增草稿入库单
export function insertStockIn(data) {
    return request({
        url: '/wms/stockIn',
        method: 'post',
        data: data,
    })
}

// 修改草稿入库单
export function updateStockIn(data) {
    return request({
        url: '/wms/stockIn/' + data.stockInId,
        method: 'put',
        data: data,
    })
}

// 删除单张草稿入库单
export function deleteStockInById(stockInId) {
    return request({
        url: '/wms/stockIn/' + stockInId,
        method: 'delete',
    })
}

// 批量删除草稿入库单
export function deleteStockIns(stockInIds) {
    return request({
        url: '/wms/stockIn/batch',
        method: 'delete',
        data: { stockInIds: stockInIds },
    })
}

// 草稿提交审核
export function submitStockIn(stockInId) {
    return request({
        url: '/wms/stockIn/' + stockInId + '/submit',
        method: 'post',
    })
}

// 审核通过
export function approveStockIn(stockInId) {
    return request({
        url: '/wms/stockIn/' + stockInId + '/approve',
        method: 'post',
    })
}

// 驳回审核
export function rejectStockIn(stockInId) {
    return request({
        url: '/wms/stockIn/' + stockInId + '/reject',
        method: 'post',
    })
}

// 取消入库单
export function cancelStockIn(stockInId) {
    return request({
        url: '/wms/stockIn/' + stockInId + '/cancel',
        method: 'post',
    })
}

// 执行入库
export function executeStockIn(stockInId) {
    return request({
        url: '/wms/stockIn/' + stockInId + '/execute',
        method: 'post',
    })
}
