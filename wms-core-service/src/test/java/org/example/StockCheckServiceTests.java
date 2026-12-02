package org.example;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.example.entity.*;
import org.example.exception.StockCheckException;
import org.example.mapper.*;
import org.example.service.impl.StockCheckServiceImpl;
import org.example.utils.SecurityUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class StockCheckServiceTests {
    @BeforeAll static void init() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), StockCheck.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), StockCheckItem.class);
    }

    private final StockCheckMapper checks = mock(StockCheckMapper.class);
    private final StockCheckItemMapper items = mock(StockCheckItemMapper.class);
    private final InventoryMapper inventories = mock(InventoryMapper.class);
    private final InventoryLogMapper logs = mock(InventoryLogMapper.class);
    private final StockCheckServiceImpl service = new StockCheckServiceImpl(checks, items, inventories, logs,
            mock(AreaMapper.class), mock(LocationMapper.class), mock(GoodsMapper.class),
            mock(GoodsCategoryMapper.class), mock(SecurityUtils.class));

    @Test void auditAppliesSignedDifferenceAndWritesInventoryLog() {
        StockCheck check = check(2);
        StockCheckItem item = item(10, 8, -2);
        when(checks.selectByIdForUpdate(7L)).thenReturn(check);
        when(items.selectItemsByCheckId(7L)).thenReturn(List.of(item));
        when(checks.update(isNull(), any())).thenReturn(1);
        when(inventories.subtractStockOutQty(1L, 2L, 3L, "B1", 2)).thenReturn(1);
        Inventory current = new Inventory(); current.setQty(8);
        when(inventories.selectByKeyForUpdate(1L, 2L, 3L, "B1")).thenReturn(current);
        when(logs.insert(any(InventoryLog.class))).thenReturn(1);

        assertEquals(1, service.auditCheck(7L));
        verify(logs).insert(argThat((InventoryLog log) -> log.getBizType() == 5
                && log.getBeforeQty() == 10 && log.getChangeQty() == -2 && log.getAfterQty() == 8
                && "PD202610300001".equals(log.getBizNo())));
    }

    @Test void submitRejectsUncountedItem() {
        when(checks.selectByIdForUpdate(7L)).thenReturn(check(1));
        when(items.selectItemsByCheckId(7L)).thenReturn(List.of(item(10, null, null)));

        assertThrows(StockCheckException.class, () -> service.submitCheck(7L));
        verify(checks, never()).update(isNull(), any());
    }


    private StockCheck check(int status) {
        StockCheck value = new StockCheck();
        value.setCheckId(7L); value.setCheckNo("PD202610300001");
        value.setWarehouseId(1L); value.setTotalItems(1); value.setStatus(status);
        return value;
    }
    private StockCheckItem item(int book, Integer actual, Integer diff) {
        StockCheckItem value = new StockCheckItem();
        value.setItemId(9L); value.setCheckId(7L); value.setGoodsId(3L);
        value.setLocationId(2L); value.setBatchNo("B1");
        value.setBookQty(book); value.setActualQty(actual); value.setDiffQty(diff);
        return value;
    }
}
