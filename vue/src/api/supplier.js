import request from '@/utils/request'

// 查询供应商列表
export function listSuppliers(params) {
    return request({
        url: '/wms/supplier',
        method: 'get',
        params: params,
    })
}

// 查询供应商详情
export function selectSupplierById(supplierId) {
    return request({
        url: '/wms/supplier/' + supplierId,
        method: 'get',
    })
}

// 新增供应商
export function insertSupplier(data) {
    return request({
        url: '/wms/supplier',
        method: 'post',
        data: data,
    })
}

// 修改供应商
export function updateSupplier(data) {
    return request({
        url: '/wms/supplier/' + data.supplierId,
        method: 'put',
        data: data,
    })
}

// 删除供应商
export function deleteSupplierById(supplierId) {
    return request({
        url: '/wms/supplier/' + supplierId,
        method: 'delete',
    })
}

// 批量删除供应商
export function deleteSuppliers(supplierIds) {
    return request({
        url: '/wms/supplier/batch',
        method: 'delete',
        data: { supplierIds: supplierIds },
    })
}

// 导出供应商 Excel 表，返回文件 Blob
export function exportSuppliers(params) {
    return request({
        url: '/wms/supplier/export',
        method: 'get',
        params: params,
        responseType: 'blob',
    })
}

// 下载供应商导入模板
export function downloadSupplierTemplate() {
    return request({
        url: '/wms/supplier/importTemplate',
        method: 'get',
        responseType: 'blob',
    })
}

// 导入供应商文件，浏览器自动设置 multipart boundary。
export function importSuppliers(file) {
    const data = new FormData()
    data.append('file', file)
    return request({
        url: '/wms/supplier/import',
        method: 'post',
        data: data,
    })
}
