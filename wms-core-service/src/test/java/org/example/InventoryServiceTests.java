package org.example;

import org.example.entity.Inventory;
import org.example.mapper.InventoryLogMapper;
import org.example.mapper.InventoryMapper;
import org.example.mapper.StockWarningMapper;
import org.example.service.impl.InventoryServiceImpl;
import org.example.vo.InventorySumVo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class InventoryServiceTests {
    private final InventoryMapper inventories = mock(InventoryMapper.class);
    private final InventoryServiceImpl service = new InventoryServiceImpl(inventories, mock(InventoryLogMapper.class), mock(StockWarningMapper.class));

    @Test
    void fillsNamesAndQuantitiesAcrossMultipleLocations() {
        var first = inventory(10, 2, "中央仓", "A-01");
        var second = inventory(7, 1, "中央仓", "A-02");
        when(inventories.selectInventoryListByGoodsId(3L)).thenReturn(List.of(first, second));
        var sum = new InventorySumVo();
        sum.setGoodsId(3L); sum.setTotalQty(17L); sum.setAvailableQty(14L);
        when(inventories.selectInventorySumByGoodsIds(List.of(3L))).thenReturn(List.of(sum));

        var result = service.selectInventoryListByGoodsId(3L);

        assertEquals(2, result.size());
        assertEquals("中央仓", result.get(0).getWarehouseName());
        assertEquals("A-01", result.get(0).getLocationCode());
        assertEquals("A-02", result.get(1).getLocationCode());
        assertEquals(17, result.get(0).getTotalQty());
        assertEquals(17, result.get(1).getTotalQty());
        assertEquals(8, result.get(0).getAvailableQty());
        assertEquals(6, result.get(1).getAvailableQty());
        verify(inventories).selectInventorySumByGoodsIds(List.of(3L));
    }

    @Test
    void emptyInventorySkipsLookupQueries() {
        when(inventories.selectInventoryListByGoodsId(3L)).thenReturn(List.of());
        assertEquals(List.of(), service.selectInventoryListByGoodsId(3L));
        assertEquals(List.of(), service.selectInventorySumByGoodsIds(List.of()));
        verify(inventories, never()).selectInventorySumByGoodsIds(any());
    }

    private Inventory inventory(int qty, int frozenQty, String warehouseName, String locationCode) {
        var record = new Inventory();
        record.setGoodsId(3L);
        record.setQty(qty);
        record.setFrozenQty(frozenQty);
        record.setWarehouseName(warehouseName);
        record.setLocationCode(locationCode);
        return record;
    }
}
