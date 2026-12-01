package org.example;

import org.example.controller.InventoryController;
import org.example.exception.GlobalExceptionHandler;
import org.example.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class InventoryListControllerTests {
    private final InventoryService service = mock(InventoryService.class);

    @Test
    void inventoryListBindsFiltersAndReturnsEmptyPage() throws Exception {
        when(service.selectInventoryList(any(), any())).thenAnswer(call -> call.getArgument(0));
        var mvc = MockMvcBuilders.standaloneSetup(new InventoryController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();

        mvc.perform(get("/wms/inventory").param("pageNum", "2").param("pageSize", "5")
                        .param("warehouseId", "1").param("goodsKeyword", "电池"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pageNum").value(2))
                .andExpect(jsonPath("$.data.pageSize").value(5))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(0));
        verify(service).selectInventoryList(any(), argThat(filter ->
                Long.valueOf(1).equals(filter.getWarehouseId()) && "电池".equals(filter.getGoodsKeyword())));
    }

    @Test
    void logListBindsFiltersAndReturnsEmptyPage() throws Exception {
        when(service.selectLogList(any(), any())).thenAnswer(call -> call.getArgument(0));
        var mvc = MockMvcBuilders.standaloneSetup(new InventoryController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();

        mvc.perform(get("/wms/inventory/logs").param("bizType", "2")
                        .param("bizNo", "CK2026").param("pageSize", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pageSize").value(20))
                .andExpect(jsonPath("$.data.records.length()").value(0));
        verify(service).selectLogList(any(), argThat(filter ->
                Integer.valueOf(2).equals(filter.getBizType()) && "CK2026".equals(filter.getBizNo())));
    }
}
