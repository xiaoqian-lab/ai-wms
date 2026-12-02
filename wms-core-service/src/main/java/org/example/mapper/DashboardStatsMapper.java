package org.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.entity.DashboardStats;
import org.example.entity.DashboardTrend;

import java.util.List;

public interface DashboardStatsMapper{

    /**
     * 库存概况：在库总数量 / 有库存SKU数 / 有存货库位数(仅统计 qty>0)
     */
    DashboardStats selectInventoryStats();

    /**
     * 入库概况：今日/本月已入库单量与数量 + 待审核单量(按 create_time 口径近似)
     */
    DashboardStats selectStockInStats();

    /**
     * 出库概况：今日/本月已出库单量与数量 + 待审核单量(口径同入库)
     */
    DashboardStats selectStockOutStats();

    /**
     * 其他待办：待审核调整单数 + 进行中盘点单数
     */
    DashboardStats selectTodoStats();

    /**
     * 按制单日期汇总已完成出入库单。startDate 为 yyyy-MM-dd：近 7 天传今天减 6 天，近 30 天传今天减 29 天。
     */
    List<DashboardTrend> selectTrendList(@Param("startDate") String startDate);
}
