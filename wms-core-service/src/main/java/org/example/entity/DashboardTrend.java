package org.example.entity;

import lombok.Data;

@Data
public class DashboardTrend {
    // 日期 yyyy-MM-dd
    private String date;
    // 当日入库数量
    private Long inQty;
    // 当日入库单量
    private Long inCount;
    // 当日出库数量
    private Long outQty;
    // 当日出库单量
    private Long outCount;

}
