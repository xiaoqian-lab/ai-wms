package org.example;

import org.example.controller.InventoryController;
import org.example.entity.StockWarning;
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

    @Test
    void inventoryListBindsAreaIdForWarehouseTree() throws Exception {
        when(service.selectInventoryList(any(), any())).thenAnswer(call -> call.getArgument(0));
        var mvc = MockMvcBuilders.standaloneSetup(new InventoryController(service)).build();

        mvc.perform(get("/wms/inventory").param("areaId", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records.length()").value(0));
        verify(service).selectInventoryList(any(), argThat(filter -> Long.valueOf(12).equals(filter.getAreaId())));
    }

    @Test
    void warningListBindsFiltersAndReturnsEmptyPage() throws Exception {
        when(service.selectStockWarning(any(), any())).thenAnswer(call -> call.getArgument(0));
        var mvc = MockMvcBuilders.standaloneSetup(new InventoryController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();

        mvc.perform(get("/wms/inventory/warnings").param("warningType", "1")
                        .param("goodsKeyword", "鼠标").param("pageNum", "2").param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pageNum").value(2))
                .andExpect(jsonPath("$.data.pageSize").value(5))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(0));
        verify(service).selectStockWarning(any(), argThat(filter ->
                Integer.valueOf(1).equals(filter.getWarningType()) && "鼠标".equals(filter.getGoodsKeyword())));
    }

    @Test
    void warningListReturnsCalculatedFields() throws Exception {
        when(service.selectStockWarning(any(), any())).thenAnswer(call -> {
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<StockWarning> page = call.getArgument(0);
            var warning = new StockWarning();
            warning.setGoodsId(7L);
            warning.setGoodsCode("GOODS007");
            warning.setGoodsName("鼠标");
            warning.setCategoryName("电脑配件");
            warning.setTotalQty(5);
            warning.setMinStock(20);
            warning.setWarningType(1);
            warning.setDiffQty(15);
            warning.setGoodsKeyword("不应返回");
            page.setRecords(java.util.List.of(warning));
            page.setTotal(1);
            return page;
        });
        var mvc = MockMvcBuilders.standaloneSetup(new InventoryController(service)).build();

        mvc.perform(get("/wms/inventory/warnings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].goodsCode").value("GOODS007"))
                .andExpect(jsonPath("$.data.records[0].categoryName").value("电脑配件"))
                .andExpect(jsonPath("$.data.records[0].diffQty").value(15))
                .andExpect(jsonPath("$.data.records[0].goodsKeyword").doesNotExist());
    }
}
