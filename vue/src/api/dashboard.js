import request from '@/utils/request'

// 查询首页库存、入出库和待办统计
export function dashboardStats(){
    return request({
        url: '/wms/dashboard/stats',
        method: 'get'
    })
}

// 查询近 7 天或近 30 天的每日出入库趋势
export function dashboardTrend(days) {
    return request({
        url: '/wms/dashboard/stats/trend',
        method: 'get',
        params: { days: days },
    })
}
