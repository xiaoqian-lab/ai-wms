import request from '@/utils/request'

// 分页查询仓库
export function warehousePage(params) {
    return request({
        url: '/wms/warehouse',
        method: 'get',
        params: params,
    })
}

// 查询仓库、库区、库位树
export function warehouseTree() {
    return request({
        url: '/wms/warehouse/tree',
        method: 'get',
    })
}

// 查询全部仓库
export function warehouseAll() {
    return request({
        url: '/wms/warehouse/all',
        method: 'get',
    })
}

// 查询仓库详情
export function warehouseDetail(warehouseId) {
    return request({
        url: '/wms/warehouse/' + warehouseId,
        method: 'get',
    })
}

// 新增仓库
export function warehouseCreate(data) {
    return request({
        url: '/wms/warehouse',
        method: 'post',
        data: data,
    })
}

// 修改仓库
export function warehouseUpdate(warehouseId, data) {
    return request({
        url: '/wms/warehouse/' + warehouseId,
        method: 'put',
        data: data,
    })
}

// 删除仓库
export function warehouseDelete(warehouseIds) {
    return request({
        url: '/wms/warehouse/' + warehouseIds.join(','),
        method: 'delete',
    })
}

// 分页查询库区
export function areaPage(params) {
    return request({
        url: '/wms/area',
        method: 'get',
        params: params,
    })
}

// 查询库区列表
export function areaList(params) {
    return request({
        url: '/wms/area/list',
        method: 'get',
        params: params,
    })
}

// 查询库区详情
export function areaDetail(areaId) {
    return request({
        url: '/wms/area/' + areaId,
        method: 'get',
    })
}

// 新增库区
export function areaCreate(data) {
    return request({
        url: '/wms/area',
        method: 'post',
        data: data,
    })
}

// 修改库区
export function areaUpdate(areaId, data) {
    return request({
        url: '/wms/area/' + areaId,
        method: 'put',
        data: data,
    })
}

// 删除库区
export function areaDelete(areaIds) {
    return request({
        url: '/wms/area/' + areaIds.join(','),
        method: 'delete',
    })
}

// 分页查询库位
export function locationPage(params) {
    return request({
        url: '/wms/location',
        method: 'get',
        params: params,
    })
}

// 查询库位详情
export function locationDetail(locationId) {
    return request({
        url: '/wms/location/' + locationId,
        method: 'get',
    })
}

// 新增库位
export function locationCreate(data) {
    return request({
        url: '/wms/location',
        method: 'post',
        data: data,
    })
}

// 修改库位
export function locationUpdate(locationId, data) {
    return request({
        url: '/wms/location/' + locationId,
        method: 'put',
        data: data,
    })
}

// 删除库位
export function locationDelete(locationIds) {
    return request({
        url: '/wms/location/' + locationIds.join(','),
        method: 'delete',
    })
}
