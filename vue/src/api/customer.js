import request from '@/utils/request'

// 查询客户列表
export function listCustomers(params) {
    return request({
        url: '/wms/customer',
        method: 'get',
        params: params,
    })
}

// 查询客户详情
export function selectCustomerById(customerId) {
    return request({
        url: '/wms/customer/' + customerId,
        method: 'get',
    })
}

// 新增客户
export function insertCustomer(data) {
    return request({
        url: '/wms/customer',
        method: 'post',
        data: data,
    })
}

// 修改客户
export function updateCustomer(data) {
    return request({
        url: '/wms/customer/' + data.customerId,
        method: 'put',
        data: data,
    })
}

// 删除客户
export function deleteCustomerById(customerId) {
    return request({
        url: '/wms/customer/' + customerId,
        method: 'delete',
    })
}

// 批量删除客户
export function deleteCustomers(customerIds) {
    return request({
        url: '/wms/customer/batch',
        method: 'delete',
        data: { customerIds: customerIds },
    })
}

// 导出客户 Excel 表，返回文件 Blob
export function exportCustomers(params) {
    return request({
        url: '/wms/customer/export',
        method: 'get',
        params: params,
        responseType: 'blob',
    })
}

// 下载客户导入模板
export function downloadCustomerTemplate() {
    return request({
        url: '/wms/customer/importTemplate',
        method: 'get',
        responseType: 'blob',
    })
}

// 导入客户文件，浏览器自动设置 multipart boundary。
export function importCustomers(file) {
    const data = new FormData()
    data.append('file', file)
    return request({
        url: '/wms/customer/import',
        method: 'post',
        data: data,
    })
}
