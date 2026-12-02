import request from '@/utils/request'

// 分页查询盘点单
export function listStockCheck(params) {
    return request({ url: '/wms/stockCheck', method: 'get', params: params })
}

// 查询盘点单及全部明细
export function selectStockCheckById(checkId) {
    return request({ url: '/wms/stockCheck/' + checkId, method: 'get' })
}

// 创建盘点单并生成库存快照
export function insertStockCheck(data) {
    return request({ url: '/wms/stockCheck', method: 'post', data: data })
}

// 开始盘点
export function startStockCheck(checkId) {
    return request({ url: '/wms/stockCheck/' + checkId + '/start', method: 'post' })
}

// 保存实盘明细，data 包含 checkId 和 itemList
export function saveStockCheckItems(data) {
    return request({ url: '/wms/stockCheck/' + data.checkId + '/items', method: 'put', data: data })
}

// 提交盘点审核
export function submitStockCheck(checkId) {
    return request({ url: '/wms/stockCheck/' + checkId + '/submit', method: 'post' })
}

// 审核盘点并按差异调账
export function auditStockCheck(checkId) {
    return request({ url: '/wms/stockCheck/' + checkId + '/audit', method: 'post' })
}

// 驳回盘点
export function rejectStockCheck(checkId) {
    return request({ url: '/wms/stockCheck/' + checkId + '/reject', method: 'post' })
}

// 取消盘点
export function cancelStockCheck(checkId) {
    return request({ url: '/wms/stockCheck/' + checkId + '/cancel', method: 'post' })
}

// 删除一张待盘点单
export function deleteStockCheckById(checkId) {
    return request({ url: '/wms/stockCheck/' + checkId, method: 'delete' })
}

// 批量删除待盘点单
export function deleteStockChecks(checkIds) {
    return request({ url: '/wms/stockCheck/batch', method: 'delete', data: { checkIds: checkIds } })
}
