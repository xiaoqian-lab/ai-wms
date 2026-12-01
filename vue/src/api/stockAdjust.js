import request from '@/utils/request'

// 分页查询库存调整单
export function listStockAdjust(params) {
    return request({
        url: '/wms/stockAdjust',
        method: 'get',
        params: params,
    })
}

// 查询库存调整单详情
export function selectStockAdjustById(adjustId) {
    return request({
        url: '/wms/stockAdjust/' + adjustId,
        method: 'get',
    })
}

// 新增草稿库存调整单
export function insertStockAdjust(data) {
    return request({
        url: '/wms/stockAdjust',
        method: 'post',
        data: data,
    })
}

// 修改草稿库存调整单
export function updateStockAdjust(data) {
    return request({
        url: '/wms/stockAdjust/' + data.adjustId,
        method: 'put',
        data: data,
    })
}

// 删除单张草稿库存调整单
export function deleteStockAdjustById(adjustId) {
    return request({
        url: '/wms/stockAdjust/' + adjustId,
        method: 'delete',
    })
}

// 批量删除草稿库存调整单
export function deleteStockAdjusts(adjustIds) {
    return request({
        url: '/wms/stockAdjust/batch',
        method: 'delete',
        data: { adjustIds: adjustIds },
    })
}

// 提交库存调整单审核
export function submitStockAdjust(adjustId) {
    return request({
        url: '/wms/stockAdjust/' + adjustId + '/submit',
        method: 'post',
    })
}

// 审核通过库存调整单
export function auditStockAdjust(adjustId) {
    return request({
        url: '/wms/stockAdjust/' + adjustId + '/audit',
        method: 'post',
    })
}

// 驳回库存调整单
export function rejectStockAdjust(adjustId) {
    return request({
        url: '/wms/stockAdjust/' + adjustId + '/reject',
        method: 'post',
    })
}

// 取消库存调整单
export function cancelStockAdjust(adjustId) {
    return request({
        url: '/wms/stockAdjust/' + adjustId + '/cancel',
        method: 'post',
    })
}

// 执行库存调整
export function executeStockAdjust(adjustId) {
    return request({
        url: '/wms/stockAdjust/' + adjustId + '/execute',
        method: 'post',
    })
}
