package org.example;

import org.example.controller.StockMoveController;
import org.example.enums.BaseCode;
import org.example.exception.GlobalExceptionHandler;
import org.example.exception.StockMoveException;
import org.example.service.StockMoveService;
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

class StockMoveControllerTests {
    private final StockMoveService service = mock(StockMoveService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new StockMoveController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void emptyPageAndMissingDetailHaveExpectedResponses() throws Exception {
        when(service.selectStockMoveList(any(), any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(get("/wms/stockMove").param("pageNum", "2").param("pageSize", "5")
                        .param("status", "0").param("goodsKeyword", "GOOD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pageNum").value(2))
                .andExpect(jsonPath("$.data.pageSize").value(5))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(0));
        verify(service).selectStockMoveList(any(), argThat(filter -> filter.getStatus() == 0
                && "GOOD".equals(filter.getGoodsKeyword())));

        when(service.selectStockMoveByMoveId(7L)).thenThrow(new StockMoveException(BaseCode.STOCK_MOVE_NOT_FOUND));
        mvc.perform(get("/wms/stockMove/7")).andExpect(status().isNotFound());
    }

    @Test
    void updatesAndActionsUsePathIdsAndBatchBody() throws Exception {
        mvc.perform(post("/wms/stockMove").contentType(MediaType.APPLICATION_JSON)
                .content("{\"warehouseId\":1,\"goodsId\":3,\"qty\":2}"))
                .andExpect(status().isOk());
        verify(service).insertStockMove(argThat(input -> input.getWarehouseId() == 1L && input.getQty() == 2));

        mvc.perform(put("/wms/stockMove/7").contentType(MediaType.APPLICATION_JSON)
                .content("{\"moveId\":99,\"qty\":2}"))
                .andExpect(status().isOk());
        verify(service).updateStockMove(argThat(input -> input.getMoveId() == 7L));

        mvc.perform(delete("/wms/stockMove/7")).andExpect(status().isOk());
        verify(service).deleteStockMoveByMoveIds(org.mockito.AdditionalMatchers.aryEq(new Long[]{7L}));

        mvc.perform(delete("/wms/stockMove/batch").contentType(MediaType.APPLICATION_JSON)
                .content("{\"moveIds\":[7,8]}"))
                .andExpect(status().isOk());
        verify(service).deleteStockMoveByMoveIds(org.mockito.AdditionalMatchers.aryEq(new Long[]{7L, 8L}));

        mvc.perform(post("/wms/stockMove/7/cancel")).andExpect(status().isOk());
        mvc.perform(post("/wms/stockMove/7/execute")).andExpect(status().isOk());
        verify(service).cancelStockMove(7L);
        verify(service).executeStockMove(7L);
    }
}
