package org.example;

import org.example.controller.InventoryController;
import org.example.controller.StockInController;
import org.example.controller.StockInItemController;
import org.example.entity.StockIn;
import org.example.entity.StockInItem;
import org.example.exception.GlobalExceptionHandler;
import org.example.exception.StockInException;
import org.example.enums.BaseCode;
import org.example.service.InventoryService;
import org.example.service.StockInService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StockInInventoryControllerTests {
    private final StockInService stockIns = mock(StockInService.class);
    private final InventoryService inventories = mock(InventoryService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new StockInController(stockIns),
                        new StockInItemController(stockIns),
                        new InventoryController(inventories))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void stockInListReturnsPageVoIncludingEmptyPage() throws Exception {
        when(stockIns.selectStockInList(any(), any())).thenAnswer(call -> call.getArgument(0));

        mvc.perform(get("/wms/stockIn").param("pageNum", "2").param("pageSize", "5")
                        .param("status", "0").param("createTimeStart", "2026-10-01")
                        .param("createTimeEnd", "2026-10-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pageNum").value(2))
                .andExpect(jsonPath("$.data.pageSize").value(5))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(0));
        verify(stockIns).selectStockInList(any(), argThat(filter -> filter.getStatus() == 0
                && java.time.LocalDate.of(2026, 10, 1).equals(filter.getCreateTimeStart())
                && java.time.LocalDate.of(2026, 10, 31).equals(filter.getCreateTimeEnd())));
        mvc.perform(get("/wms/stockIn").param("pageSize", "0"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/wms/stockIn").param("createTimeStart", "2026-11-01")
                        .param("createTimeEnd", "2026-10-01"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void stockInDetailAndMutationsBindExpectedIds() throws Exception {
        when(stockIns.selectStockInByStockInId(7L)).thenThrow(new StockInException(BaseCode.STOCK_IN_NOT_FOUND));
        mvc.perform(get("/wms/stockIn/7")).andExpect(status().isNotFound());

        when(stockIns.insertStockIn(any())).thenReturn(2);
        mvc.perform(post("/wms/stockIn").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"inType\":1,\"warehouseId\":1,\"items\":[]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").value(2));
        when(stockIns.updateStockIn(any())).thenReturn(3);
        mvc.perform(put("/wms/stockIn/7").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stockInId\":99,\"inType\":1}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").value(3));
        verify(stockIns).updateStockIn(argThat(input -> input.getStockInId() == 7L));

        mvc.perform(delete("/wms/stockIn/batch").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stockInIds\":[7,8]}"))
                .andExpect(status().isOk());
        verify(stockIns).deleteStockInByStockInIds(org.mockito.AdditionalMatchers.aryEq(new Long[]{7L, 8L}));
        mvc.perform(delete("/wms/stockIn/7")).andExpect(status().isOk());
        verify(stockIns).deleteStockInByStockInIds(org.mockito.AdditionalMatchers.aryEq(new Long[]{7L}));
    }

    @Test
    void stockInItemsReturnRowsAndMissingParentReturns404() throws Exception {
        var stockIn = new StockIn();
        var item = new StockInItem();
        item.setItemId(12L);
        item.setGoodsId(3L);
        stockIn.setItems(List.of(item));
        when(stockIns.selectStockInByStockInId(8L)).thenReturn(stockIn);
        mvc.perform(get("/wms/stockInItem/8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].itemId").value(12))
                .andExpect(jsonPath("$.data[0].goodsId").value(3));

        when(stockIns.selectStockInByStockInId(9L))
                .thenThrow(new StockInException(BaseCode.STOCK_IN_NOT_FOUND));
        mvc.perform(get("/wms/stockInItem/9")).andExpect(status().isNotFound());
    }

    @Test
    void stockInActionsRouteToMatchingServiceMethods() throws Exception {
        mvc.perform(post("/wms/stockIn/7/submit")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockIn/7/approve")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockIn/7/reject")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockIn/7/cancel")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockIn/7/execute")).andExpect(status().isOk());
        verify(stockIns).submitStockIn(7L);
        verify(stockIns).approveStockIn(7L);
        verify(stockIns).rejectStockIn(7L);
        verify(stockIns).cancelStockIn(7L);
        verify(stockIns).executeStockIn(7L);
    }

    @Test
    void inventoryQueriesExposeDistributionSumsAndLogPage() throws Exception {
        when(inventories.selectInventoryListByGoodsId(3L)).thenReturn(List.of());
        mvc.perform(get("/wms/inventory/goods/3"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(0));
        mvc.perform(get("/wms/inventory/sums").param("goodsIds", "3,4"))
                .andExpect(status().isOk());
        verify(inventories).selectInventorySumByGoodsIds(List.of(3L, 4L));

        when(inventories.selectLogListByGoodsId(any(), eq(3L)))
                .thenAnswer(call -> call.getArgument(0));
        mvc.perform(get("/wms/inventory/goods/3/logs")
                        .param("pageNum", "2").param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pageNum").value(2))
                .andExpect(jsonPath("$.data.records.length()").value(0));
        verify(inventories).selectLogListByGoodsId(argThat(page -> {
            assertEquals(2, page.getCurrent());
            return page.getSize() == 5;
        }), eq(3L));
    }
}
