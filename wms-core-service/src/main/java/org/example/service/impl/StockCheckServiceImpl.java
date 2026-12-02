package org.example.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.example.entity.*;
import org.example.enums.BaseCode;
import org.example.exception.StockCheckException;
import org.example.mapper.*;
import org.example.service.StockCheckService;
import org.example.utils.SecurityUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StockCheckServiceImpl implements StockCheckService {
    private final StockCheckMapper checks;
    private final StockCheckItemMapper items;
    private final InventoryMapper inventories;
    private final InventoryLogMapper logs;
    private final AreaMapper areas;
    private final LocationMapper locations;
    private final GoodsMapper goods;
    private final GoodsCategoryMapper categories;
    private final SecurityUtils security;

    @Override
    public Page<StockCheck> selectStockCheckList(Page<StockCheck> page, StockCheck filter) {
        if (page == null || page.getCurrent() < 1 || page.getSize() < 1 || page.getSize() > 100)
            throw invalid("分页参数无效");
        return checks.selectStockCheckList(page, filter == null ? new StockCheck() : filter);
    }

    @Override
    public StockCheck selectStockCheckByCheckId(Long checkId) {
        id(checkId);
        StockCheck check = checks.selectStockCheckByCheckId(checkId);
        if (check == null) throw missing();
        check.setItemList(items.selectItemsByCheckId(checkId));
        return check;
    }

    @Override
    @Transactional
    public int insertStockCheck(StockCheck input) {
        if (input == null || input.getScope() == null || input.getScope() < 1 || input.getScope() > 4)
            throw invalid("盘点范围无效");

        Long warehouseId = input.getWarehouseId();
        id(warehouseId);
        if (checks.lockWarehouse(warehouseId) == null) throw invalid("仓库不存在");

        if (checks.selectUnfinishedCount(warehouseId) > 0) throw invalid("该仓库已有未完成盘点单");

        Set<Long> categoryIds = Set.of(), goodsIds = Set.of();
        Long areaId = null, categoryId = null;
        String goodsIdText = null;
        if (input.getScope() == 2) {
            areaId = input.getAreaId();
            Area area = areaId == null ? null : areas.selectById(areaId);
            if (area == null || !warehouseId.equals(area.getWarehouseId())) throw invalid("盘点库区不属于所选仓库");
        } else if (input.getScope() == 3) {
            categoryId = input.getCategoryId();
            if (categoryId == null || categories.selectById(categoryId) == null) throw invalid("商品分类不存在");
            categoryIds = descendantIds(categoryId);
        } else if (input.getScope() == 4) {
            goodsIds = parseGoodsIds(input.getGoodsIds());
            for (Long goodsId : goodsIds) if (goods.selectById(goodsId) == null) throw invalid("指定商品不存在");
            goodsIdText = String.join(",", goodsIds.stream().map(String::valueOf).toList());
            if (goodsIdText.length() > 1000) throw invalid("指定商品过多");
        }
        if (input.getRemark() != null && input.getRemark().length() > 500) throw invalid("备注不能超过500个字符");
        List<Inventory> snapshot = inventories.selectList(Wrappers.<Inventory>lambdaQuery()
                .eq(Inventory::getWarehouseId, warehouseId).gt(Inventory::getQty, 0));
        List<Inventory> selected = new ArrayList<>();
        for (Inventory inventory : snapshot) {
            if (input.getScope() == 2) {
                Location location = locations.selectById(inventory.getLocationId());
                if (location == null || !areaId.equals(location.getAreaId())) continue;
            } else if (input.getScope() == 3) {
                Goods product = goods.selectById(inventory.getGoodsId());
                if (product == null || !categoryIds.contains(product.getCategoryId())) continue;
            } else if (input.getScope() == 4 && !goodsIds.contains(inventory.getGoodsId())) continue;
            selected.add(inventory);
        }
        if (selected.isEmpty()) throw invalid("盘点范围内没有正库存记录");
        // 生成盘点单号
        String prefix = "PD" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String maxNo = checks.selectStockCheckMaxNo(prefix);
        int sequence = maxNo == null ? 1 : maxNo.matches(prefix + "\\d{4}") ? Integer.parseInt(maxNo.substring(prefix.length())) + 1 : 10000;
        if (sequence > 9999) throw invalid("当天盘点单流水号已用尽");

        StockCheck record = new StockCheck();
        record.setCheckNo(prefix + String.format(Locale.ROOT, "%04d", sequence));
        record.setScope(input.getScope());
        record.setWarehouseId(warehouseId);
        record.setAreaId(areaId);
        record.setCategoryId(categoryId);
        record.setGoodsIds(goodsIdText);
        record.setTotalItems(selected.size());
        record.setStatus(0);
        record.setRemark(input.getRemark());
        record.setCreateBy(security.getCurrentUsername());
        if (record.getCreateBy().length() > 50) throw invalid("制单人名称过长");
        try {
            if (checks.insert(record) != 1 || record.getCheckId() == null)
                throw new IllegalStateException("盘点单写入失败");
        } catch (DuplicateKeyException ex) {
            throw invalid("盘点单号已存在，请重试");
        }

        for (Inventory inventory : selected) {
            StockCheckItem item = new StockCheckItem();
            item.setCheckId(record.getCheckId());
            item.setGoodsId(inventory.getGoodsId());
            item.setLocationId(inventory.getLocationId());
            item.setBatchNo(inventory.getBatchNo());
            item.setBookQty(inventory.getQty());
            if (items.insert(item) != 1) throw new IllegalStateException("盘点快照写入失败");
        }
        return 1;
    }

    @Override
    @Transactional
    public int startCheck(Long checkId) {
        return transition(checkId, 0, 1);
    }

    @Override
    @Transactional
    public int saveCheckItems(StockCheck input) {
        if (input == null) throw invalid("盘点单不能为空");
        StockCheck check = locked(input.getCheckId());
        requireStatus(check, 1);
        if (input.getItemList() == null || input.getItemList().isEmpty()) throw invalid("请选择盘点明细");
        Set<Long> valid = new HashSet<>(), seen = new HashSet<>();
        for (StockCheckItem item : items.selectItemsByCheckId(check.getCheckId())) valid.add(item.getItemId());
        int count = 0;
        for (StockCheckItem item : input.getItemList()) {
            if (item == null || item.getItemId() == null || !seen.add(item.getItemId()) || !valid.contains(item.getItemId())
                    || item.getActualQty() == null || item.getActualQty() < 0) throw invalid("盘点明细或实盘数量无效");
            int rows = items.update(null, Wrappers.<StockCheckItem>lambdaUpdate()
                    .eq(StockCheckItem::getItemId, item.getItemId()).eq(StockCheckItem::getCheckId, check.getCheckId())
                    .set(StockCheckItem::getActualQty, item.getActualQty()).set(StockCheckItem::getDiffQty, null));
            if (rows != 1) throw invalid("盘点明细已变化，请刷新后重试");
            count += rows;
        }
        return count;
    }

    @Override
    @Transactional
    public int submitCheck(Long checkId) {
        StockCheck check = locked(checkId);
        requireStatus(check, 1);
        List<StockCheckItem> lines = items.selectItemsByCheckId(checkId);
        if (lines.isEmpty() || lines.size() != check.getTotalItems()) throw invalid("盘点明细不完整");
        for (StockCheckItem item : lines) {
            if (item.getActualQty() == null || item.getActualQty() < 0 || item.getBookQty() == null)
                throw invalid("请先录入全部实盘数量");
            int diff = Math.subtractExact(item.getActualQty(), item.getBookQty());
            if (items.update(null, Wrappers.<StockCheckItem>lambdaUpdate()
                    .eq(StockCheckItem::getItemId, item.getItemId()).eq(StockCheckItem::getCheckId, checkId)
                    .set(StockCheckItem::getDiffQty, diff)) != 1) throw invalid("盘点明细已变化，请刷新后重试");
        }
        return updateStatus(checkId, 1, 2);
    }

    @Override
    @Transactional
    public int auditCheck(Long checkId) {
        StockCheck check = locked(checkId);
        requireStatus(check, 2);
        List<StockCheckItem> lines = items.selectItemsByCheckId(checkId);
        if (lines.isEmpty() || lines.size() != check.getTotalItems()) throw invalid("盘点明细不完整");
        int updated = updateStatus(checkId, 2, 3);
        for (StockCheckItem item : lines) {
            if (item.getDiffQty() == null || item.getActualQty() == null || item.getBookQty() == null
                    || item.getDiffQty() != Math.subtractExact(item.getActualQty(), item.getBookQty()))
                throw invalid("盘点差异无效");
            int diff = item.getDiffQty();
            if (diff == 0) continue;
            int rows = diff > 0
                    ? inventories.addStockInQty(check.getWarehouseId(), item.getLocationId(), item.getGoodsId(), item.getBatchNo(), diff)
                    : inventories.subtractStockOutQty(check.getWarehouseId(), item.getLocationId(), item.getGoodsId(), item.getBatchNo(), -diff);
            if (diff < 0 && rows != 1) throw invalid("可用库存不足，无法完成盘亏调账");
            if (diff > 0 && rows < 1) throw new IllegalStateException("盘盈调账失败");
            Inventory current = inventories.selectByKeyForUpdate(check.getWarehouseId(), item.getLocationId(), item.getGoodsId(), item.getBatchNo());
            if (current == null || current.getQty() == null) throw new IllegalStateException("实时库存数量异常");
            int before = Math.subtractExact(current.getQty(), diff);
            if (before < 0) throw new IllegalStateException("实时库存数量异常");
            InventoryLog log = new InventoryLog();
            log.setBizType(5);
            log.setBizNo(check.getCheckNo());
            log.setWarehouseId(check.getWarehouseId());
            log.setLocationId(item.getLocationId());
            log.setGoodsId(item.getGoodsId());
            log.setBatchNo(item.getBatchNo());
            log.setBeforeQty(before);
            log.setChangeQty(diff);
            log.setAfterQty(current.getQty());
            if (logs.insert(log) != 1) throw new IllegalStateException("盘点流水写入失败");
        }
        return updated;
    }

    @Override
    @Transactional
    public int rejectCheck(Long checkId) {
        return transition(checkId, 2, 1);
    }

    @Override
    @Transactional
    public int cancelCheck(Long checkId) {
        StockCheck check = locked(checkId);
        if (check.getStatus() == null || check.getStatus() < 0 || check.getStatus() > 2)
            throw invalid("当前状态不能取消");
        return updateStatus(checkId, check.getStatus(), 4);
    }

    @Override
    @Transactional
    public int deleteStockCheckByCheckIds(Long[] checkIds) {
        if (checkIds == null || checkIds.length == 0 || checkIds.length > 1000)
            throw invalid("盘点单ID必须包含1到1000个正整数");
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        for (Long checkId : checkIds) {
            id(checkId);
            ids.add(checkId);
        }
        for (Long checkId : ids) requireStatus(locked(checkId), 0);
        int deleted = 0;
        for (Long checkId : ids) {
            items.deleteByCheckId(checkId);
            int rows = checks.delete(Wrappers.<StockCheck>lambdaQuery().eq(StockCheck::getCheckId, checkId).eq(StockCheck::getStatus, 0));
            if (rows != 1) throw invalid("盘点单状态已变化，请刷新后重试");
            deleted += rows;
        }
        return deleted;
    }

    private int transition(Long checkId, int from, int to) {
        StockCheck check = locked(checkId);
        requireStatus(check, from);
        return updateStatus(checkId, from, to);
    }

    private int updateStatus(Long checkId, int from, int to) {
        int rows = checks.update(null, Wrappers.<StockCheck>lambdaUpdate()
                .eq(StockCheck::getCheckId, checkId).eq(StockCheck::getStatus, from).set(StockCheck::getStatus, to));
        if (rows != 1) throw invalid("盘点单状态已变化，请刷新后重试");
        return rows;
    }

    private StockCheck locked(Long checkId) {
        id(checkId);
        StockCheck check = checks.selectByIdForUpdate(checkId);
        if (check == null) throw missing();
        return check;
    }

    private Set<Long> descendantIds(Long parentId) {
        Set<Long> ids = new HashSet<>(Set.of(parentId));
        List<GoodsCategory> all = categories.selectList(null);
        boolean changed;
        do {
            changed = false;
            for (GoodsCategory category : all)
                if (ids.contains(category.getParentId()) && ids.add(category.getCategoryId())) changed = true;
        } while (changed);
        return ids;
    }

    private Set<Long> parseGoodsIds(String text) {
        if (text == null || text.isBlank() || text.length() > 1000) throw invalid("请选择指定商品");
        Set<Long> ids = new LinkedHashSet<>();
        try {
            for (String part : text.split(",", -1)) {
                long value = Long.parseLong(part.trim());
                if (value <= 0) throw new NumberFormatException();
                ids.add(value);
            }
        } catch (NumberFormatException ex) {
            throw invalid("指定商品ID格式无效");
        }
        return ids;
    }

    private void requireStatus(StockCheck check, int expected) {
        if (!Integer.valueOf(expected).equals(check.getStatus())) throw invalid("当前盘点单状态不允许此操作");
    }

    private void id(Long value) {
        if (value == null || value <= 0) throw invalid("ID必须为正整数");
    }

    private StockCheckException invalid(String message) {
        return new StockCheckException(message);
    }

    private StockCheckException missing() {
        return new StockCheckException(BaseCode.STOCK_CHECK_NOT_FOUND);
    }
}
