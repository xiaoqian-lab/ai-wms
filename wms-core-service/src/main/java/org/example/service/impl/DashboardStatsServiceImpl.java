package org.example.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.entity.DashboardStats;
import org.example.entity.DashboardTrend;
import org.example.enums.BaseCode;
import org.example.exception.BusinessException;
import org.example.mapper.DashboardStatsMapper;
import org.example.service.DashboardStatsService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardStatsServiceImpl implements DashboardStatsService {

    private final DashboardStatsMapper dashboardStatsMapper;

    @Override
    public DashboardStats selectDashboardStats() {
        // 获取库存概况数据
        DashboardStats stats = dashboardStatsMapper.selectInventoryStats();

        // 获取入库概况
        DashboardStats stockInStats = dashboardStatsMapper.selectStockInStats();

        // 获取出库概况
        DashboardStats stockOutStats = dashboardStatsMapper.selectStockOutStats();

        // 获取待办概况
        DashboardStats todoStats = dashboardStatsMapper.selectTodoStats();

        stats.setTodayInCount(stockInStats.getTodayInCount());
        stats.setTodayInQty(stockInStats.getTodayInQty());
        stats.setMonthInCount(stockInStats.getMonthInCount());
        stats.setMonthInQty(stockInStats.getMonthInQty());
        stats.setPendingInCount(stockInStats.getPendingInCount());
        stats.setTodayOutCount(stockOutStats.getTodayOutCount());
        stats.setTodayOutQty(stockOutStats.getTodayOutQty());
        stats.setMonthOutCount(stockOutStats.getMonthOutCount());
        stats.setMonthOutQty(stockOutStats.getMonthOutQty());
        stats.setPendingOutCount(stockOutStats.getPendingOutCount());
        stats.setPendingAdjustCount(todoStats.getPendingAdjustCount());
        stats.setCheckingCount(todoStats.getCheckingCount());
        return stats;
    }

    @Override
    public List<DashboardTrend> selectTrendList(Integer days) {
        if (days == null || (days != 7 && days != 30)) {
            throw new BusinessException(BaseCode.INVALID_ARGUMENT, "days 仅支持 7 或 30");
        }
        // 近n天包含今天：今天 -（N-1）
        String startDate = LocalDate.now().minusDays(days - 1).toString();
        return dashboardStatsMapper.selectTrendList(startDate);
    }
}
