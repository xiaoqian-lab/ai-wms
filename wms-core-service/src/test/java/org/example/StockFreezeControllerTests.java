package org.example;

import org.example.controller.StockFreezeController;
import org.example.entity.StockFreeze;
import org.example.enums.BaseCode;
import org.example.exception.GlobalExceptionHandler;
import org.example.exception.StockFreezeException;
import org.example.service.StockFreezeService;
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

class StockFreezeControllerTests {
    private final StockFreezeService service = mock(StockFreezeService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new StockFreezeController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void listBindsFiltersAndReturnsEmptyPage() throws Exception {
        when(service.selectStockFreezeList(any(), any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(get("/wms/stockFreeze").param("pageNum", "2").param("pageSize", "5")
                        .param("freezeType", "2").param("status", "0").param("goodsKeyword", "GOODS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pageNum").value(2))
                .andExpect(jsonPath("$.data.pageSize").value(5))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(0));
        verify(service).selectStockFreezeList(any(), argThat(filter -> filter.getFreezeType() == 2
                && filter.getStatus() == 0 && "GOODS".equals(filter.getGoodsKeyword())));
    }

    @Test
    void detailReturnsRecordOrBusiness404() throws Exception {
        StockFreeze record = new StockFreeze();
        record.setFreezeId(7L);
        record.setFreezeNo("DJ202612020001");
        when(service.selectStockFreezeByFreezeId(7L)).thenReturn(record);
        mvc.perform(get("/wms/stockFreeze/7")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.freezeNo").value("DJ202612020001"));

        when(service.selectStockFreezeByFreezeId(8L))
                .thenThrow(new StockFreezeException(BaseCode.STOCK_FREEZE_NOT_FOUND));
        mvc.perform(get("/wms/stockFreeze/8")).andExpect(status().isNotFound());
    }

    @Test
    void createAndUnfreezeUseBodyAndPathId() throws Exception {
        mvc.perform(post("/wms/stockFreeze").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warehouseId\":1,\"locationId\":2,\"goodsId\":3,\"qty\":5,\"freezeType\":1}"))
                .andExpect(status().isOk());
        verify(service).insertStockFreeze(argThat(input -> input.getWarehouseId() == 1L
                && input.getLocationId() == 2L && input.getQty() == 5));

        mvc.perform(post("/wms/stockFreeze/7/unfreeze").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"freezeId\":99,\"thisUnfreezeQty\":2}"))
                .andExpect(status().isOk());
        verify(service).unfreezeStockFreeze(argThat(input -> input.getFreezeId() == 7L
                && input.getThisUnfreezeQty() == 2));
    }
}
