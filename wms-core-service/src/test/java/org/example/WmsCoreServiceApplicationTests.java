package org.example;

import org.apache.ibatis.session.SqlSessionFactory;
import org.example.entity.StockIn;
import org.example.entity.StockWarning;
import org.example.entity.Inventory;
import org.example.entity.StockFreeze;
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

        var warningProperties = configuration.getResultMap("org.example.mapper.StockWarningMapper.StockWarningResult")
                .getResultMappings().stream().map(mapping -> mapping.getProperty()).collect(Collectors.toSet());
        assertEquals(Set.of("goodsId", "goodsCode", "goodsName", "categoryName", "spec", "unit",
                "minStock", "maxStock", "totalQty", "warningType", "diffQty"), warningProperties);
        var warning = new StockWarning();
        warning.setWarningType(1);
        warning.setGoodsKeyword(" 鼠标 ");
        var warningStatement = configuration.getMappedStatement("org.example.mapper.StockWarningMapper.selectStockWarning");
        var lowWarningSql = warningStatement.getBoundSql(java.util.Map.of("query", warning)).getSql().toLowerCase();
        assertTrue(lowWarningSql.contains("g.min_stock is not null"));
        assertTrue(lowWarningSql.contains("g.goods_code like"));
        assertTrue(lowWarningSql.contains("order by warning_type, g.goods_id"));
        warning.setWarningType(2);
        var highWarningSql = warningStatement.getBoundSql(java.util.Map.of("query", warning)).getSql().toLowerCase();
        assertTrue(highWarningSql.contains("g.max_stock is not null"));
        warning.setWarningType(null);
        var allWarningSql = warningStatement.getBoundSql(java.util.Map.of("query", warning)).getSql().toLowerCase();
        assertTrue(allWarningSql.contains("or (g.max_stock is not null"));

        var inventory = new Inventory();
        inventory.setAreaId(12L);
        var inventorySql = configuration.getMappedStatement("org.example.mapper.InventoryMapper.selectInventoryList")
                .getBoundSql(java.util.Map.of("inventory", inventory)).getSql().toLowerCase();
        assertTrue(inventorySql.contains("l.area_id = ?"));
        assertTrue(inventorySql.contains("v.qty > 0"));
        assertTrue(configuration.getResultMap("org.example.mapper.InventoryMapper.InventoryResult")
                .getResultMappings().stream().anyMatch(mapping -> "areaId".equals(mapping.getProperty())));

        var freezeProperties = configuration.getResultMap("org.example.mapper.StockFreezeMapper.StockFreezeResult")
                .getResultMappings().stream().map(mapping -> mapping.getProperty()).collect(Collectors.toSet());
        assertEquals(Set.of("freezeId", "freezeNo", "warehouseId", "locationId", "goodsId", "batchNo",
                "qty", "unfreezeQty", "freezeType", "reason", "status", "unfreezeBy", "unfreezeTime",
                "createBy", "createTime", "remark", "warehouseName", "locationCode", "goodsCode",
                "goodsName"), freezeProperties);
        var freeze = new StockFreeze();
        freeze.setFreezeNo(" DJ2026 ");
        freeze.setStatus(0);
        freeze.setFreezeType(1);
        freeze.setWarehouseId(1L);
        freeze.setGoodsKeyword("鼠标");
        freeze.setBeginTime("2026-10-01");
        freeze.setEndTime("2026-10-31");
        var freezeListSql = configuration.getMappedStatement("org.example.mapper.StockFreezeMapper.selectStockFreezeList")
                .getBoundSql(java.util.Map.of("stockFreeze", freeze)).getSql().toLowerCase();
        assertTrue(freezeListSql.contains("sf.freeze_no like"));
        assertTrue(freezeListSql.contains("sf.status = ?"));
        assertTrue(freezeListSql.contains("sf.freeze_type = ?"));
        assertTrue(freezeListSql.contains("sf.warehouse_id = ?"));
        assertTrue(freezeListSql.contains("g.goods_code like"));
        assertTrue(freezeListSql.contains("sf.create_time < date_add(?, interval 1 day)"));
        assertTrue(freezeListSql.contains("order by sf.freeze_id desc"));
        assertTrue(configuration.hasStatement("org.example.mapper.StockFreezeMapper.selectStockFreezeByFreezeId"));
        assertTrue(configuration.hasStatement("org.example.mapper.StockFreezeMapper.selectStockFreezeMaxNo"));
    }

}
