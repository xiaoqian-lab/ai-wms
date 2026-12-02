package org.example;

import org.example.controller.StockCheckController;
import org.example.enums.BaseCode;
import org.example.exception.GlobalExceptionHandler;
import org.example.exception.StockCheckException;
import org.example.service.StockCheckService;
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

class StockCheckControllerTests {
    private final StockCheckService service = mock(StockCheckService.class);
    private MockMvc mvc;

    @BeforeEach void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new StockCheckController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test void emptyPageAndMissingDetail() throws Exception {
        when(service.selectStockCheckList(any(), any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(get("/wms/stockCheck").param("pageNum", "2").param("pageSize", "5").param("status", "0"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.pageNum").value(2))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(0));
        verify(service).selectStockCheckList(any(), argThat(filter -> filter.getStatus() == 0));
        when(service.selectStockCheckByCheckId(7L)).thenThrow(new StockCheckException(BaseCode.STOCK_CHECK_NOT_FOUND));
        mvc.perform(get("/wms/stockCheck/7")).andExpect(status().isNotFound());
    }

    @Test void pathIdWinsForItemsAndBatchDeleteUsesNamedField() throws Exception {
        mvc.perform(put("/wms/stockCheck/7/items").contentType(MediaType.APPLICATION_JSON)
                .content("{\"checkId\":99,\"itemList\":[{\"itemId\":3,\"actualQty\":5}]}"))
                .andExpect(status().isOk());
        verify(service).saveCheckItems(argThat(check -> check.getCheckId() == 7L
                && check.getItemList().get(0).getActualQty() == 5));
        mvc.perform(delete("/wms/stockCheck/batch").contentType(MediaType.APPLICATION_JSON)
                .content("{\"checkIds\":[7,8]}"))
                .andExpect(status().isOk());
        verify(service).deleteStockCheckByCheckIds(org.mockito.AdditionalMatchers.aryEq(new Long[]{7L, 8L}));
        mvc.perform(post("/wms/stockCheck/7/start")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockCheck/7/submit")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockCheck/7/audit")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockCheck/7/reject")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockCheck/7/cancel")).andExpect(status().isOk());
        verify(service).startCheck(7L);
        verify(service).submitCheck(7L);
        verify(service).auditCheck(7L);
        verify(service).rejectCheck(7L);
        verify(service).cancelCheck(7L);
    }
}
