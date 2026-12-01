package org.example;

import org.example.controller.StockAdjustController;
import org.example.enums.BaseCode;
import org.example.exception.GlobalExceptionHandler;
import org.example.exception.StockAdjustException;
import org.example.service.StockAdjustService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StockAdjustControllerTests {
    private final StockAdjustService service = mock(StockAdjustService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new StockAdjustController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void emptyPageAndMissingDetailHaveExpectedResponses() throws Exception {
        when(service.selectStockAdjustList(any(), any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(get("/wms/stockAdjust").param("pageNum", "2").param("pageSize", "5")
                        .param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pageNum").value(2))
                .andExpect(jsonPath("$.data.pageSize").value(5))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(0));
        verify(service).selectStockAdjustList(any(), argThat(filter -> filter.getStatus() == 0));

        when(service.selectStockAdjustByAdjustId(7L))
                .thenThrow(new StockAdjustException(BaseCode.STOCK_ADJUST_NOT_FOUND));
        mvc.perform(get("/wms/stockAdjust/7")).andExpect(status().isNotFound());
    }

    @Test
    void mutationsBindIdsAndRouteToMatchingActions() throws Exception {
        mvc.perform(put("/wms/stockAdjust/7").contentType(MediaType.APPLICATION_JSON)
                .content("{\"adjustId\":99,\"adjustType\":1}"))
                .andExpect(status().isOk());
        verify(service).updateStockAdjust(argThat(input -> input.getAdjustId() == 7L));

        mvc.perform(delete("/wms/stockAdjust/batch").contentType(MediaType.APPLICATION_JSON)
                .content("{\"adjustIds\":[7,8]}"))
                .andExpect(status().isOk());
        verify(service).deleteStockAdjustByAdjustIds(org.mockito.AdditionalMatchers.aryEq(new Long[]{7L, 8L}));

        mvc.perform(post("/wms/stockAdjust/7/submit")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockAdjust/7/audit")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockAdjust/7/reject")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockAdjust/7/cancel")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockAdjust/7/execute")).andExpect(status().isOk());
        verify(service).submitStockAdjust(7L);
        verify(service).auditStockAdjust(7L);
        verify(service).rejectStockAdjust(7L);
        verify(service).cancelStockAdjust(7L);
        verify(service).executeStockAdjust(7L);
    }
}
