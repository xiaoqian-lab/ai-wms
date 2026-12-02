package org.example.entity;

import lombok.Data;

/**
 * 首页看板统计对象
 * 库存概览 入库概况 出库概况 待办概览
 */
@Data
public class DashboardStats {
    // 在库总数量
    private Long totalQty;
    // 有库存的SKU数
    private Long skuCount;
    // 有存货的库位数
    private Long locationCount;

    //今日入库单量(已入库status=3, 按create_time口径, 单据无独立执行时间字段)
    private Long todayInCount;
    //今日入库数量
    private Long todayInQty;
    //本月入库单量
    private Long monthInCount;
    //本月入库数量
    private Long monthInQty;

    //今日出库单量(已出库 status=3, 口径同入库)
    private Long todayOutCount;
    //今日出库数量
    private Long todayOutQty;
    //本月出库单量
    private Long monthOutCount;
    //本月出库数量
    private Long monthOutQty;

    //待审核入库单数(status=1)
    private Long pendingInCount;
    //待审核出库单数(status=1)
    private Long pendingOutCount;
    //待审核调整单数(status=1)
    private Long pendingAdjustCount;
    //进行中盘点单数(待盘点0/盘点中1/待审核2, 未到终态都算待办)
    private Long checkingCount;
}
