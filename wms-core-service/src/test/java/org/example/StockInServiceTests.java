package org.example;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.example.entity.*;
import org.example.enums.BaseCode;
import org.example.exception.StockInException;
import org.example.mapper.*;
import org.example.service.impl.StockInServiceImpl;
import org.example.utils.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StockInServiceTests {
    @BeforeAll
    static void initializeStockInMetadata() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), StockIn.class);
    }

    private final StockInMapper stockIns = mock(StockInMapper.class);
    private final StockInItemMapper items = mock(StockInItemMapper.class);
    private final WarehouseMapper warehouses = mock(WarehouseMapper.class);
    private final SupplierMapper suppliers = mock(SupplierMapper.class);
    private final GoodsMapper goods = mock(GoodsMapper.class);
    private final LocationMapper locations = mock(LocationMapper.class);
    private final AreaMapper areas = mock(AreaMapper.class);
    private final SecurityUtils securityUtils = mock(SecurityUtils.class);
    private final InventoryLogMapper logs = mock(InventoryLogMapper.class);
    private final InventoryMapper inventories = mock(InventoryMapper.class);
    private final StockInServiceImpl service = new StockInServiceImpl(stockIns, items,
            warehouses, suppliers, mock(CustomerMapper.class), goods, locations, areas,
            logs, inventories, securityUtils);

    @Test
    void insertsDraftAndLinksItemsToGeneratedHeaderId() {
        var stockIn = validDraft();
        var item = stockIn.getItems().getFirst();
        var second = new StockInItem();
        second.setGoodsId(1L);
        second.setLocationId(1L);
        second.setQty(3);
        stockIn.setItems(List.of(item, second));
        stockIn.setStockInId(99L);
        stockIn.setCreateBy("forged");
        item.setItemId(88L);
        when(securityUtils.getCurrentUsername()).thenReturn("tester");
        when(stockIns.selectStockInMaxNo(anyString())).thenAnswer(call -> call.<String>getArgument(0) + "0007");
        when(stockIns.insert(stockIn)).thenAnswer(call -> {
            stockIn.setStockInId(42L);
            return 1;
        });
        when(items.insert(item)).thenReturn(1);
        when(items.insert(second)).thenReturn(1);

        assertEquals(3, service.insertStockIn(stockIn));
        assertTrue(stockIn.getStockInNo().matches("RK\\d{8}0008"));
        assertEquals(8, stockIn.getTotalQty());
        assertEquals(0, stockIn.getStatus());
        assertEquals("tester", stockIn.getCreateBy());
        assertEquals(42L, item.getStockInId());
        assertEquals(42L, second.getStockInId());
        assertNull(item.getItemId());
        verify(stockIns).insert(stockIn);
        verify(items).insert(item);
        verify(items).insert(second);
    }

    @Test
    void firstDailyNumberStartsAtOneAndFailedItemInsertThrows() {
        var stockIn = validDraft();
        when(securityUtils.getCurrentUsername()).thenReturn("tester");
        when(stockIns.insert(stockIn)).thenAnswer(call -> {
            stockIn.setStockInId(42L);
            return 1;
        });

        assertThrows(IllegalStateException.class, () -> service.insertStockIn(stockIn));
        assertTrue(stockIn.getStockInNo().matches("RK\\d{8}0001"));
        verify(items).insert(stockIn.getItems().getFirst());
    }

    @Test
    void updatesOnlyDraftFieldsAndReplacesAllItems() {
        var stockIn = validDraft();
        stockIn.setStockInId(7L);
        stockIn.setStockInNo("forged-number");
        stockIn.setCreateBy("forged-user");
        var item = stockIn.getItems().getFirst();
        item.setItemId(99L);
        item.setStockInId(99L);
        var existing = new StockIn();
        existing.setStatus(0);
        when(stockIns.selectById(7L)).thenReturn(existing);
        when(stockIns.update(isNull(), any())).thenReturn(1);
        when(items.deleteByStockInIdInt(7L)).thenReturn(2);
        when(items.insert(item)).thenReturn(1);

        assertEquals(4, service.updateStockIn(stockIn));
        assertNull(item.getItemId());
        assertEquals(7L, item.getStockInId());
        verify(stockIns).update(isNull(), argThat(wrapper -> {
            String sql = wrapper.getSqlSegment();
            return sql.contains("status") && sql.contains("stock_in_id")
                    && !sql.contains("stock_in_no") && !sql.contains("create_by")
                    && !sql.contains("create_time");
        }));
        verify(items).deleteByStockInIdInt(7L);
        verify(items).insert(item);
        verifyNoInteractions(securityUtils);
    }

    @Test
    void refusesUpdateWhenDraftStateChanged() {
        var stockIn = validDraft();
        stockIn.setStockInId(7L);
        var existing = new StockIn();
        existing.setStatus(0);
        when(stockIns.selectById(7L)).thenReturn(existing);

        assertThrows(StockInException.class, () -> service.updateStockIn(stockIn));
        verify(items, never()).deleteByStockInIdInt(anyLong());
        verify(items, never()).insert(any(StockInItem.class));
    }

    @Test
    void deletesValidatedDraftsAndTheirItemsOncePerId() {
        var draft = new StockIn();
        draft.setStatus(0);
        when(stockIns.selectById(1L)).thenReturn(draft);
        when(stockIns.selectById(2L)).thenReturn(draft);
        when(stockIns.delete(any())).thenReturn(1);

        assertEquals(2, service.deleteStockInByStockInIds(new Long[]{1L, 2L, 1L}));
        verify(stockIns, times(1)).selectById(1L);
        verify(stockIns, times(1)).selectById(2L);
        verify(items, times(1)).deleteByStockInIdInt(1L);
        verify(items, times(1)).deleteByStockInIdInt(2L);
        verify(stockIns, times(2)).delete(any());
    }

    @Test
    void rejectsEntireDeleteBatchBeforeMutationWhenOneIsNotDraft() {
        var draft = new StockIn();
        draft.setStatus(0);
        var approved = new StockIn();
        approved.setStatus(2);
        when(stockIns.selectById(1L)).thenReturn(draft);
        when(stockIns.selectById(2L)).thenReturn(approved);

        var error = assertThrows(StockInException.class,
                () -> service.deleteStockInByStockInIds(new Long[]{1L, 2L}));
        assertEquals(BaseCode.INVALID_ARGUMENT, error.getBaseCode());
        verify(items, never()).deleteByStockInIdInt(anyLong());
        verify(stockIns, never()).delete(any());
    }

    @Test
    void refusesDeletionIfDraftStatusChangesAfterValidation() {
        var draft = new StockIn();
        draft.setStatus(0);
        when(stockIns.selectById(1L)).thenReturn(draft);

        assertThrows(StockInException.class,
                () -> service.deleteStockInByStockInIds(new Long[]{1L}));
        verify(items).deleteByStockInIdInt(1L);
    }

    @Test
    void transitionsOnlyThroughAllowedApprovalStates() {
        var stockIn = new StockIn();
        when(stockIns.selectById(7L)).thenReturn(stockIn);
        when(stockIns.update(isNull(), any())).thenReturn(1);

        stockIn.setStatus(0);
        assertEquals(1, service.submitStockIn(7L));
        assertEquals(1, service.cancelStockIn(7L));
        stockIn.setStatus(1);
        assertEquals(1, service.approveStockIn(7L));
        assertEquals(1, service.rejectStockIn(7L));
        assertEquals(1, service.cancelStockIn(7L));
        verify(stockIns, times(5)).update(isNull(), argThat(wrapper ->
                wrapper.getSqlSegment().contains("stock_in_id")
                        && wrapper.getSqlSegment().contains("status")
                        && wrapper.getSqlSet().contains("status")));
    }

    @Test
    void rejectsMissingIdsAndForbiddenApprovalTransitions() {
        var invalid = assertThrows(StockInException.class, () -> service.submitStockIn(0L));
        assertEquals(BaseCode.INVALID_ARGUMENT, invalid.getBaseCode());
        var missing = assertThrows(StockInException.class, () -> service.approveStockIn(7L));
        assertEquals(BaseCode.STOCK_IN_NOT_FOUND, missing.getBaseCode());
        var stockIn = new StockIn();
        stockIn.setStatus(2);
        when(stockIns.selectById(7L)).thenReturn(stockIn);
        assertEquals(BaseCode.INVALID_ARGUMENT,
                assertThrows(StockInException.class, () -> service.rejectStockIn(7L)).getBaseCode());
        assertEquals(BaseCode.INVALID_ARGUMENT,
                assertThrows(StockInException.class, () -> service.cancelStockIn(7L)).getBaseCode());
        verify(stockIns, never()).update(isNull(), any());
    }

    @Test
    void rejectsApprovalTransitionIfStatusChangedBeforeUpdate() {
        var stockIn = new StockIn();
        stockIn.setStatus(0);
        when(stockIns.selectById(7L)).thenReturn(stockIn);

        assertEquals(BaseCode.INVALID_ARGUMENT,
                assertThrows(StockInException.class, () -> service.submitStockIn(7L)).getBaseCode());
    }

    @Test
    void executesApprovedStockInAndLogsSequentialQuantities() {
        var header = approvedStockIn(8);
        var first = stockInItem(5);
        var second = stockInItem(3);
        second.setBatchNo(null);
        when(stockIns.selectById(7L)).thenReturn(header);
        when(items.selectItemByStockInId(7L)).thenReturn(List.of(first, second));
        when(stockIns.update(isNull(), any())).thenReturn(1);
        when(inventories.addStockInQty(1L, 2L, 3L, "", 5)).thenReturn(1);
        when(inventories.addStockInQty(1L, 2L, 3L, "", 3)).thenReturn(2);
        var afterFirst = new Inventory(); afterFirst.setQty(15);
        var afterSecond = new Inventory(); afterSecond.setQty(18);
        when(inventories.selectByKeyForUpdate(1L, 2L, 3L, ""))
                .thenReturn(afterFirst, afterSecond);
        when(logs.insert(any(InventoryLog.class))).thenReturn(1);

        assertEquals(1, service.executeStockIn(7L));
        var captor = ArgumentCaptor.forClass(InventoryLog.class);
        verify(logs, times(2)).insert(captor.capture());
        var written = captor.getAllValues();
        assertEquals(10, written.get(0).getBeforeQty());
        assertEquals(15, written.get(0).getAfterQty());
        assertEquals(5, written.get(0).getChangeQty());
        assertEquals(15, written.get(1).getBeforeQty());
        assertEquals(18, written.get(1).getAfterQty());
        assertEquals("RK202611300001", written.get(0).getBizNo());
        assertEquals(1, written.get(0).getBizType());
        assertEquals("", second.getBatchNo());
    }

    @Test
    void refusesExecutionWithoutApprovedMatchingDetails() {
        var header = approvedStockIn(5);
        header.setStatus(1);
        when(stockIns.selectById(7L)).thenReturn(header);
        assertThrows(StockInException.class, () -> service.executeStockIn(7L));
        header.setStatus(2);
        when(items.selectItemByStockInId(7L)).thenReturn(List.of(stockInItem(3)));
        assertThrows(StockInException.class, () -> service.executeStockIn(7L));
        verify(inventories, never()).addStockInQty(anyLong(), anyLong(), anyLong(), anyString(), anyInt());
        verify(logs, never()).insert(any(InventoryLog.class));
    }

    @Test
    void refusesExecutionWhenStatusChangedBeforeStockWrite() {
        when(stockIns.selectById(7L)).thenReturn(approvedStockIn(5));
        when(items.selectItemByStockInId(7L)).thenReturn(List.of(stockInItem(5)));

        assertThrows(StockInException.class, () -> service.executeStockIn(7L));
        verify(inventories, never()).addStockInQty(anyLong(), anyLong(), anyLong(), anyString(), anyInt());
    }

    @Test
    void failsExecutionWhenInventoryLogCannotBeWritten() {
        when(stockIns.selectById(7L)).thenReturn(approvedStockIn(5));
        when(items.selectItemByStockInId(7L)).thenReturn(List.of(stockInItem(5)));
        when(stockIns.update(isNull(), any())).thenReturn(1);
        when(inventories.addStockInQty(1L, 2L, 3L, "", 5)).thenReturn(1);
        var inventory = new Inventory(); inventory.setQty(5);
        when(inventories.selectByKeyForUpdate(1L, 2L, 3L, "")).thenReturn(inventory);

        assertThrows(IllegalStateException.class, () -> service.executeStockIn(7L));
        verify(logs).insert(any(InventoryLog.class));
    }

    private StockIn approvedStockIn(int qty) {
        var stockIn = new StockIn();
        stockIn.setStockInId(7L);
        stockIn.setStockInNo("RK202611300001");
        stockIn.setWarehouseId(1L);
        stockIn.setStatus(2);
        stockIn.setTotalQty(qty);
        return stockIn;
    }

    private StockInItem stockInItem(int qty) {
        var item = new StockInItem();
        item.setLocationId(2L);
        item.setGoodsId(3L);
        item.setQty(qty);
        item.setBatchNo("");
        return item;
    }

    private StockIn validDraft() {
        var stockIn = new StockIn();
        stockIn.setInType(5);
        stockIn.setWarehouseId(1L);
        stockIn.setCreateBy("tester");
        var item = new StockInItem();
        item.setGoodsId(1L);
        item.setLocationId(1L);
        item.setQty(5);
        stockIn.setItems(List.of(item));
        when(warehouses.selectById(1L)).thenReturn(new Warehouse());
        when(goods.selectById(1L)).thenReturn(new Goods());
        var location = new Location();
        location.setAreaId(1L);
        when(locations.selectById(1L)).thenReturn(location);
        var area = new Area();
        area.setWarehouseId(1L);
        when(areas.selectById(1L)).thenReturn(area);
        return stockIn;
    }

    @Test
    void validatesHeaderAndItemsAndSumsQuantities() {
        var stockIn = new StockIn();
        stockIn.setInType(1);
        stockIn.setBizId(1L);
        stockIn.setWarehouseId(1L);
        var first = new StockInItem(); first.setGoodsId(1L); first.setLocationId(1L); first.setQty(4);
        var second = new StockInItem(); second.setGoodsId(1L); second.setLocationId(1L); second.setQty(6);
        stockIn.setItems(List.of(first, second));
        when(warehouses.selectById(1L)).thenReturn(new Warehouse());
        when(suppliers.selectById(1L)).thenReturn(new Supplier());
        when(goods.selectById(1L)).thenReturn(new Goods());
        var location = new Location(); location.setAreaId(1L);
        when(locations.selectById(1L)).thenReturn(location);
        var area = new Area(); area.setWarehouseId(1L);
        when(areas.selectById(1L)).thenReturn(area);

        assertEquals(10, ReflectionTestUtils.<Integer>invokeMethod(service, "checkStockIn", stockIn));
        assertEquals("", first.getBatchNo());
        area.setWarehouseId(2L);
        var error = assertThrows(StockInException.class,
                () -> ReflectionTestUtils.invokeMethod(service, "checkStockIn", stockIn));
        assertEquals(BaseCode.INVALID_ARGUMENT, error.getBaseCode());
        area.setWarehouseId(1L);
        stockIn.setInType(5);
        stockIn.setBizId(null);
        assertEquals(10, ReflectionTestUtils.<Integer>invokeMethod(service, "checkStockIn", stockIn));
    }

    @Test
    void detailIncludesOnlyItsQueriedItems() {
        var stockIn = new StockIn();
        stockIn.setStockInId(5L);
        stockIn.setWarehouseName("中央仓");
        var item = new StockInItem();
        item.setItemId(9L);
        item.setGoodsName("无线蓝牙鼠标");
        when(stockIns.selectStockInByStockId(5L)).thenReturn(stockIn);
        when(items.selectItemByStockInId(5L)).thenReturn(List.of(item));

        var result = service.selectStockInByStockInId(5L);

        assertEquals("中央仓", result.getWarehouseName());
        assertEquals(List.of(item), result.getItems());
        verify(items).selectItemByStockInId(5L);
    }

    @Test
    void missingOrInvalidIdDoesNotQueryItems() {
        var invalid = assertThrows(StockInException.class, () -> service.selectStockInByStockInId(0L));
        assertEquals(BaseCode.INVALID_ARGUMENT, invalid.getBaseCode());
        var missing = assertThrows(StockInException.class, () -> service.selectStockInByStockInId(5L));
        assertEquals(BaseCode.STOCK_IN_NOT_FOUND, missing.getBaseCode());
        verifyNoInteractions(items);
    }
}
