package org.example;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.example.entity.Area;
import org.example.entity.Goods;
import org.example.entity.Inventory;
import org.example.entity.InventoryLog;
import org.example.entity.Location;
import org.example.entity.StockMove;
import org.example.entity.Warehouse;
import org.example.exception.StockMoveException;
import org.example.mapper.AreaMapper;
import org.example.mapper.GoodsMapper;
import org.example.mapper.InventoryLogMapper;
import org.example.mapper.InventoryMapper;
import org.example.mapper.LocationMapper;
import org.example.mapper.StockMoveMapper;
import org.example.mapper.WarehouseMapper;
import org.example.service.impl.StockMoveServiceImpl;
import org.example.utils.SecurityUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class StockMoveServiceTests {
    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), StockMove.class);
    }

    private final StockMoveMapper moves = mock(StockMoveMapper.class);
    private final WarehouseMapper warehouses = mock(WarehouseMapper.class);
    private final AreaMapper areas = mock(AreaMapper.class);
    private final LocationMapper locations = mock(LocationMapper.class);
    private final GoodsMapper goods = mock(GoodsMapper.class);
    private final InventoryMapper inventories = mock(InventoryMapper.class);
    private final InventoryLogMapper logs = mock(InventoryLogMapper.class);
    private final StockMoveServiceImpl service = new StockMoveServiceImpl(
            moves, warehouses, areas, locations, goods, inventories, logs, mock(SecurityUtils.class));

    @Test
    void executeTransfersBetweenLocationsAndWritesTwoSignedLogs() {
        when(moves.selectById(7L)).thenReturn(move());
        validReferences();
        when(moves.update(isNull(), any())).thenReturn(1);
        when(inventories.subtractStockOutQty(1L, 2L, 3L, "B1", 2)).thenReturn(1);
        when(inventories.addStockInQty(1L, 5L, 3L, "B1", 2)).thenReturn(1);
        Inventory source = new Inventory();
        source.setQty(8);
        Inventory destination = new Inventory();
        destination.setQty(5);
        when(inventories.selectByKeyForUpdate(1L, 2L, 3L, "B1")).thenReturn(source);
        when(inventories.selectByKeyForUpdate(1L, 5L, 3L, "B1")).thenReturn(destination);
        when(logs.insert(any(InventoryLog.class))).thenReturn(1);

        assertEquals(1, service.executeStockMove(7L));
        verify(logs).insert(argThat((InventoryLog log) -> log.getBizType() == 4
                && log.getLocationId() == 2L && log.getBeforeQty() == 10
                && log.getChangeQty() == -2 && log.getAfterQty() == 8
                && "YK202610300001".equals(log.getBizNo())));
        verify(logs).insert(argThat((InventoryLog log) -> log.getBizType() == 4
                && log.getLocationId() == 5L && log.getBeforeQty() == 3
                && log.getChangeQty() == 2 && log.getAfterQty() == 5));
    }

    @Test
    void insufficientSourceStockDoesNotCreditDestinationOrWriteLogs() {
        when(moves.selectById(7L)).thenReturn(move());
        validReferences();
        when(moves.update(isNull(), any())).thenReturn(1);
        when(inventories.subtractStockOutQty(1L, 2L, 3L, "B1", 2)).thenReturn(0);

        assertThrows(StockMoveException.class, () -> service.executeStockMove(7L));
        verify(inventories, never()).addStockInQty(any(), any(), any(), any(), any());
        verify(logs, never()).insert(any(InventoryLog.class));
    }

    @Test
    void rejectsDestinationInAnotherWarehouse() {
        when(moves.selectById(7L)).thenReturn(move());
        validReferences();
        Area wrong = new Area();
        wrong.setWarehouseId(2L);
        when(areas.selectById(6L)).thenReturn(wrong);

        assertThrows(StockMoveException.class, () -> service.executeStockMove(7L));
        verify(inventories, never()).subtractStockOutQty(any(), any(), any(), any(), any());
    }

    private StockMove move() {
        StockMove record = new StockMove();
        record.setMoveId(7L);
        record.setMoveNo("YK202610300001");
        record.setWarehouseId(1L);
        record.setGoodsId(3L);
        record.setBatchNo("B1");
        record.setFromLocationId(2L);
        record.setToLocationId(5L);
        record.setQty(2);
        record.setStatus(0);
        return record;
    }

    private void validReferences() {
        when(warehouses.selectById(1L)).thenReturn(new Warehouse());
        when(goods.selectById(3L)).thenReturn(new Goods());
        Location source = new Location();
        source.setAreaId(4L);
        Location destination = new Location();
        destination.setAreaId(6L);
        when(locations.selectById(2L)).thenReturn(source);
        when(locations.selectById(5L)).thenReturn(destination);
        Area area = new Area();
        area.setWarehouseId(1L);
        when(areas.selectById(4L)).thenReturn(area);
        when(areas.selectById(6L)).thenReturn(area);
    }
}
