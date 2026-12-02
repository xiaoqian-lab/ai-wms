package org.example.service;

import org.example.entity.DashboardStats;
import org.example.entity.DashboardTrend;

import java.util.List;

/**
 * 首页看板统计接口
 */
public interface DashboardStatsService {

    /**
     * 汇总看板统计数据
     */
    DashboardStats selectDashboardStats();

    /**
     * 近 7 天或近 30 天的出入库趋势，包含今天。
     */
    List<DashboardTrend> selectTrendList(Integer days);
}
