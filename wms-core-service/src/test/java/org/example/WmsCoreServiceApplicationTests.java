package org.example;

import org.apache.ibatis.session.SqlSessionFactory;
import org.example.entity.StockIn;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class WmsCoreServiceApplicationTests {

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @Test
    void contextLoads() {
        var configuration = sqlSessionFactory.getConfiguration();
        assertTrue(configuration.hasStatement("org.example.mapper.InventoryMapper.selectInventoryListByGoodsId"));
        assertTrue(configuration.hasStatement("org.example.mapper.InventoryMapper.selectInventorySumByGoodsIds"));
        assertTrue(configuration.hasStatement("org.example.mapper.InventoryMapper.addStockInQty"));
        assertTrue(configuration.hasStatement("org.example.mapper.InventoryMapper.selectByKeyForUpdate"));
        assertTrue(configuration.hasStatement("org.example.mapper.InventoryLogMapper.selectLogListByGoodsId"));
        var logProperties = configuration.getResultMap("org.example.mapper.InventoryLogMapper.InventoryLogResult")
                .getResultMappings().stream().map(mapping -> mapping.getProperty()).collect(Collectors.toSet());
        assertEquals(Set.of("logId", "bizType", "bizNo", "warehouseId", "locationId", "goodsId",
                "batchNo", "beforeQty", "changeQty", "afterQty", "createTime",
                "warehouseName", "locationCode", "goodsCode", "goodsName", "spec", "unit"), logProperties);
        var stockInProperties = configuration.getResultMap("org.example.mapper.StockInMapper.StockInResult")
                .getResultMappings().stream().map(mapping -> mapping.getProperty()).collect(Collectors.toSet());
        assertEquals(Set.of("stockInId", "stockInNo", "inType", "bizId", "warehouseId", "totalQty",
                "status", "createBy", "createTime", "remark", "warehouseName", "bizName"), stockInProperties);
        var itemProperties = configuration.getResultMap("org.example.mapper.StockInItemMapper.StockInItemResult")
                .getResultMappings().stream().map(mapping -> mapping.getProperty()).collect(Collectors.toSet());
        assertTrue(configuration.hasStatement("org.example.mapper.StockInItemMapper.selectItemByStockInId"));
        var itemSql = configuration.getMappedStatement("org.example.mapper.StockInItemMapper.selectItemByStockInId")
                .getBoundSql(java.util.Map.of("stockInId", 5L)).getSql().toLowerCase();
        assertTrue(itemSql.contains("where sit.stock_in_id = ?"));
        assertTrue(itemSql.contains("l.location_code"));
        assertEquals(Set.of("itemId", "stockInId", "goodsId", "qty", "price", "batchNo",
                "productionDate", "expireDate", "locationId", "goodsCode", "goodsName",
                "spec", "unit", "locationCode"), itemProperties);

        var filter = new StockIn();
        filter.setStockInNo("RK");
        filter.setStatus(0);
        filter.setCreateTimeStart(java.time.LocalDate.of(2026, 10, 1));
        filter.setCreateTimeEnd(java.time.LocalDate.of(2026, 10, 31));
        var listSql = configuration.getMappedStatement("org.example.mapper.StockInMapper.selectStockInList")
                .getBoundSql(java.util.Map.of("stockIn", filter)).getSql().toLowerCase();
        assertTrue(listSql.contains("si.stock_in_no like"));
        assertTrue(listSql.contains("si.status = ?"));
        assertTrue(listSql.contains("si.create_time >= ?"));
        assertTrue(listSql.contains("si.create_time < date_add(?, interval 1 day)"));
        assertTrue(listSql.contains("order by si.stock_in_id desc"));
    }

}
