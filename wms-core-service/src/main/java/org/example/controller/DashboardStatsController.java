package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.entity.DashboardStats;
import org.example.entity.DashboardTrend;
import org.example.enums.BaseCode;
import org.example.service.DashboardStatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "首页看板统计")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/dashboard/stats")
public class DashboardStatsController {
    private final DashboardStatsService dashboardStatsService;

    @Operation(summary = "查询首页看板统计数据")
    @GetMapping
    public ApiResponse<DashboardStats> stats() {
        return ApiResponse.ok(BaseCode.SUCCESS, dashboardStatsService.selectDashboardStats());
    }

    @Operation(summary = "查询近 7 天或近 30 天的出入库趋势")
    @GetMapping("/trend")
    public ApiResponse<List<DashboardTrend>> trend(@RequestParam(defaultValue = "7") Integer days) {
        return ApiResponse.ok(BaseCode.SUCCESS, dashboardStatsService.selectTrendList(days));
    }
}
