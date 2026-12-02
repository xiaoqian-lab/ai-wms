package org.example;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.example.entity.Area;
import org.example.entity.Location;
import org.example.entity.StockFreeze;
import org.example.entity.Warehouse;
import org.example.entity.Goods;
import org.example.exception.StockFreezeException;
import org.example.mapper.AreaMapper;
import org.example.mapper.GoodsMapper;
import org.example.mapper.InventoryMapper;
import org.example.mapper.LocationMapper;
import org.example.mapper.StockFreezeMapper;
import org.example.mapper.WarehouseMapper;
import org.example.service.impl.StockFreezeServiceImpl;
import org.example.utils.SecurityUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class StockFreezeServiceTests {
    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), StockFreeze.class);
    }

    private final StockFreezeMapper freezes = mock(StockFreezeMapper.class);
    private final WarehouseMapper warehouses = mock(WarehouseMapper.class);
    private final AreaMapper areas = mock(AreaMapper.class);
    private final LocationMapper locations = mock(LocationMapper.class);
    private final GoodsMapper goods = mock(GoodsMapper.class);
    private final InventoryMapper inventories = mock(InventoryMapper.class);
    private final SecurityUtils security = mock(SecurityUtils.class);
    private final StockFreezeServiceImpl service = new StockFreezeServiceImpl(
            freezes, warehouses, areas, locations, goods, inventories, security);

    @Test
    void creationFreezesOnlyAvailableStockAndIgnoresClientStatus() {
        validReferences();
        when(security.getCurrentUsername()).thenReturn("admin");
        when(inventories.addFrozenQty(1L, 2L, 3L, "B1", 5)).thenReturn(1);
        when(freezes.insert(any(StockFreeze.class))).thenReturn(1);
        StockFreeze input = request();
        input.setStatus(1);
        input.setUnfreezeQty(5);
        input.setFreezeNo("CLIENT");

        assertEquals(1, service.insertStockFreeze(input));
        verify(freezes).insert(argThat((StockFreeze saved) -> saved.getFreezeNo().matches("DJ\\d{8}0001")
                && saved.getStatus() == 0 && saved.getUnfreezeQty() == 0
                && saved.getQty() == 5 && "admin".equals(saved.getCreateBy())));
    }

    @Test
    void insufficientAvailableStockDoesNotCreateRecord() {
        validReferences();
        when(security.getCurrentUsername()).thenReturn("admin");

        assertThrows(StockFreezeException.class, () -> service.insertStockFreeze(request()));
        verify(freezes, never()).insert(any(StockFreeze.class));
    }

    @Test
    void partialUnfreezeUpdatesBothInventoryAndRecord() {
        StockFreeze record = existing(5, 1);
        when(freezes.selectStockFreezeByFreezeIdForUpdate(7L)).thenReturn(record);
        when(security.getCurrentUsername()).thenReturn("admin");
        when(inventories.subtractFrozenQty(1L, 2L, 3L, "B1", 2)).thenReturn(1);
        when(freezes.update(isNull(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        assertEquals(1, service.unfreezeStockFreeze(unfreezeRequest(2)));
        verify(freezes).update(isNull(), argThat((LambdaUpdateWrapper<StockFreeze> wrapper) ->
                wrapper.getSqlSet().contains("unfreeze_qty") && wrapper.getSqlSet().contains("status")
                        && wrapper.getSqlSegment().contains("unfreeze_qty")));
    }

    @Test
    void fullUnfreezeAndOverReleaseCheck() {
        StockFreeze record = existing(5, 3);
        when(freezes.selectStockFreezeByFreezeIdForUpdate(7L)).thenReturn(record);
        when(security.getCurrentUsername()).thenReturn("admin");
        when(inventories.subtractFrozenQty(1L, 2L, 3L, "B1", 2)).thenReturn(1);
        when(freezes.update(isNull(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        assertThrows(StockFreezeException.class, () -> service.unfreezeStockFreeze(unfreezeRequest(3)));
        verify(inventories, never()).subtractFrozenQty(any(), any(), any(), any(), eq(3));
        assertEquals(1, service.unfreezeStockFreeze(unfreezeRequest(2)));
        verify(freezes).update(isNull(), argThat((LambdaUpdateWrapper<StockFreeze> wrapper) ->
                wrapper.getParamNameValuePairs().values().contains(5)
                        && wrapper.getParamNameValuePairs().values().contains(1)));
    }

    private StockFreeze request() {
        StockFreeze record = new StockFreeze();
        record.setWarehouseId(1L);
        record.setLocationId(2L);
        record.setGoodsId(3L);
        record.setBatchNo("B1");
        record.setQty(5);
        record.setFreezeType(1);
        return record;
    }

    private StockFreeze existing(int qty, int unfreezeQty) {
        StockFreeze record = request();
        record.setFreezeId(7L);
        record.setQty(qty);
        record.setUnfreezeQty(unfreezeQty);
        record.setStatus(0);
        return record;
    }

    private StockFreeze unfreezeRequest(int qty) {
        StockFreeze record = new StockFreeze();
        record.setFreezeId(7L);
        record.setThisUnfreezeQty(qty);
        return record;
    }

    private void validReferences() {
        when(warehouses.selectById(1L)).thenReturn(new Warehouse());
        when(goods.selectById(3L)).thenReturn(new Goods());
        Location location = new Location();
        location.setAreaId(4L);
        when(locations.selectById(2L)).thenReturn(location);
        Area area = new Area();
        area.setWarehouseId(1L);
        when(areas.selectById(4L)).thenReturn(area);
    }
}
