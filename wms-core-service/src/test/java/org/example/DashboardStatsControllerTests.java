package org.example;

import org.example.controller.DashboardStatsController;
import org.example.entity.DashboardTrend;
import org.example.enums.BaseCode;
import org.example.exception.BusinessException;
import org.example.exception.GlobalExceptionHandler;
import org.example.mapper.DashboardStatsMapper;
import org.example.service.DashboardStatsService;
import org.example.service.impl.DashboardStatsServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DashboardStatsControllerTests {
    @Test void trendEndpointDefaultsToSevenDaysAndReturnsTrendFields() throws Exception {
        DashboardStatsService service = mock(DashboardStatsService.class);
        DashboardTrend point = new DashboardTrend();
        point.setDate("2026-12-02");
        point.setInQty(12L);
        point.setInCount(2L);
        point.setOutQty(3L);
        point.setOutCount(1L);
        when(service.selectTrendList(7)).thenReturn(List.of(point));
        when(service.selectTrendList(30)).thenReturn(List.of());
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new DashboardStatsController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();

        mvc.perform(get("/wms/dashboard/stats/trend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].date").value("2026-12-02"))
                .andExpect(jsonPath("$.data[0].inQty").value(12))
                .andExpect(jsonPath("$.data[0].inCount").value(2))
                .andExpect(jsonPath("$.data[0].outQty").value(3))
                .andExpect(jsonPath("$.data[0].outCount").value(1));
        mvc.perform(get("/wms/dashboard/stats/trend").param("days", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));
        verify(service).selectTrendList(7);
        verify(service).selectTrendList(30);
    }

    @Test void trendServiceRejectsUnsupportedDaysBeforeQuerying() {
        DashboardStatsMapper mapper = mock(DashboardStatsMapper.class);
        DashboardStatsServiceImpl service = new DashboardStatsServiceImpl(mapper);
        for (Integer days : new Integer[]{null, 0, 14, 90}) {
            BusinessException error = assertThrows(BusinessException.class, () -> service.selectTrendList(days));
            assertEquals(BaseCode.INVALID_ARGUMENT, error.getBaseCode());
        }
        verifyNoInteractions(mapper);
    }

    @Test void trendEndpointReturnsBadRequestForUnsupportedDays() throws Exception {
        DashboardStatsMapper mapper = mock(DashboardStatsMapper.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(
                        new DashboardStatsController(new DashboardStatsServiceImpl(mapper)))
                .setControllerAdvice(new GlobalExceptionHandler()).build();

        mvc.perform(get("/wms/dashboard/stats/trend").param("days", "14"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(BaseCode.INVALID_ARGUMENT.getCode()));
        verifyNoInteractions(mapper);
    }
}
