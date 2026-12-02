import request from '@/utils/request'

// 按预警类型和商品关键词分页查询库存预警
export function selectStockWarnings(params) {
    return request({
        url: '/wms/inventory/warnings',
        method: 'get',
        params: params,
    })
}
