package org.example;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.example.entity.*;
import org.example.exception.StockAdjustException;
import org.example.mapper.*;
import org.example.service.impl.StockAdjustServiceImpl;
import org.example.utils.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class StockAdjustServiceTests {
    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), StockAdjust.class);
    }

    private final StockAdjustMapper adjusts = mock(StockAdjustMapper.class);
    private final WarehouseMapper warehouses = mock(WarehouseMapper.class);
    private final AreaMapper areas = mock(AreaMapper.class);
    private final LocationMapper locations = mock(LocationMapper.class);
    private final GoodsMapper goods = mock(GoodsMapper.class);
    private final InventoryMapper inventories = mock(InventoryMapper.class);
    private final InventoryLogMapper logs = mock(InventoryLogMapper.class);
    private final StockAdjustServiceImpl service = new StockAdjustServiceImpl(
            adjusts, warehouses, areas, locations, goods, inventories, logs, mock(SecurityUtils.class));

    @Test
    void positiveAdjustmentWritesInventoryAndSignedLog() {
        StockAdjust record = adjustment(2, 5);
        when(adjusts.selectById(7L)).thenReturn(record);
        validReferences();
        when(adjusts.update(isNull(), any())).thenReturn(1);
        when(inventories.addStockInQty(1L, 2L, 3L, "B1", 5)).thenReturn(1);
        Inventory updated = new Inventory();
        updated.setQty(15);
        when(inventories.selectByKeyForUpdate(1L, 2L, 3L, "B1")).thenReturn(updated);
        when(logs.insert(any(InventoryLog.class))).thenReturn(1);

        assertEquals(1, service.executeStockAdjust(7L));
        verify(logs).insert(argThat((InventoryLog log) -> log.getBizType() == 3 && log.getBeforeQty() == 10
                && log.getChangeQty() == 5 && log.getAfterQty() == 15
                && "TZ202610300001".equals(log.getBizNo())));
    }

    @Test
    void negativeAdjustmentRejectsInsufficientAvailableStock() {
        when(adjusts.selectById(7L)).thenReturn(adjustment(1, -3));
        validReferences();
        when(adjusts.update(isNull(), any())).thenReturn(1);
        when(inventories.subtractStockOutQty(1L, 2L, 3L, "B1", 3)).thenReturn(0);

        assertThrows(StockAdjustException.class, () -> service.executeStockAdjust(7L));
        verify(logs, never()).insert(any(InventoryLog.class));
    }

    private StockAdjust adjustment(int type, int qty) {
        StockAdjust record = new StockAdjust();
        record.setAdjustId(7L);
        record.setAdjustNo("TZ202610300001");
        record.setAdjustType(type);
        record.setWarehouseId(1L);
        record.setLocationId(2L);
        record.setGoodsId(3L);
        record.setBatchNo("B1");
        record.setQty(qty);
        record.setStatus(2);
        return record;
    }

    private void validReferences() {
        when(warehouses.selectById(1L)).thenReturn(new Warehouse());
        Location location = new Location();
        location.setAreaId(4L);
        when(locations.selectById(2L)).thenReturn(location);
        Area area = new Area();
        area.setWarehouseId(1L);
        when(areas.selectById(4L)).thenReturn(area);
        when(goods.selectById(3L)).thenReturn(new Goods());
    }
}
