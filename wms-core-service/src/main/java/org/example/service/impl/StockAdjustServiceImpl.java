package org.example.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.example.entity.*;
import org.example.enums.BaseCode;
import org.example.exception.StockAdjustException;
import org.example.mapper.*;
import org.example.service.StockAdjustService;
import org.example.utils.SecurityUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;

/** 库存调整单业务与库存变动。 */
@Service
@RequiredArgsConstructor
public class StockAdjustServiceImpl implements StockAdjustService {
    private final StockAdjustMapper stockAdjustMapper;
    private final WarehouseMapper warehouseMapper;
    private final AreaMapper areaMapper;
    private final LocationMapper locationMapper;
    private final GoodsMapper goodsMapper;
    private final InventoryMapper inventoryMapper;
    private final InventoryLogMapper inventoryLogMapper;
    private final SecurityUtils securityUtils;

    @Override
    public Page<StockAdjust> selectStockAdjustList(Page<StockAdjust> page, StockAdjust filter) {
        if (page == null || page.getCurrent() < 1 || page.getSize() < 1 || page.getSize() > 100) {
            throw invalid("分页参数无效，pageSize必须为1到100");
        }
        return stockAdjustMapper.selectStockAdjustList(page, filter);
    }

    @Override
    public StockAdjust selectStockAdjustByAdjustId(Long adjustId) {
        checkId(adjustId);
        StockAdjust record = stockAdjustMapper.selectStockAdjustByAdjustId(adjustId);
        if (record == null) throw new StockAdjustException(BaseCode.STOCK_ADJUST_NOT_FOUND);
        return record;
    }

    @Override
    @Transactional
    public int insertStockAdjust(StockAdjust input) {
        validateEditable(input);
        String prefix = "TZ" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String maxNo = stockAdjustMapper.selectStockAdjustMaxNo(prefix);
        int sequence = 1;
        if (maxNo != null) {
            if (!maxNo.matches(prefix + "\\d{4}")) throw invalid("已有调整单号格式错误");
            sequence = Integer.parseInt(maxNo.substring(prefix.length())) + 1;
        }
        if (sequence > 9999) throw invalid("当天调整单流水号已用尽");
        StockAdjust record = new StockAdjust();
        record.setAdjustNo(prefix + String.format(Locale.ROOT, "%04d", sequence));
        copyEditable(input, record);
        record.setStatus(0);
        record.setCreateBy(securityUtils.getCurrentUsername());
        if (record.getCreateBy().length() > 50) throw invalid("制单人名称不能超过50个字符");
        try {
            return stockAdjustMapper.insert(record);
        } catch (DuplicateKeyException ex) {
            throw invalid("调整单号已被使用，请重试");
        }
    }

    @Override
    @Transactional
    public int updateStockAdjust(StockAdjust input) {
        if (input == null) throw invalid("调整单不能为空");
        checkId(input.getAdjustId());
        StockAdjust current = stockAdjustMapper.selectById(input.getAdjustId());
        if (current == null) throw new StockAdjustException(BaseCode.STOCK_ADJUST_NOT_FOUND);
        if (!Integer.valueOf(0).equals(current.getStatus())) throw invalid("只有草稿调整单可以修改");
        validateEditable(input);
        int rows = stockAdjustMapper.update(null, Wrappers.<StockAdjust>lambdaUpdate()
                .eq(StockAdjust::getAdjustId, input.getAdjustId()).eq(StockAdjust::getStatus, 0)
                .set(StockAdjust::getAdjustType, input.getAdjustType())
                .set(StockAdjust::getWarehouseId, input.getWarehouseId())
                .set(StockAdjust::getLocationId, input.getLocationId())
                .set(StockAdjust::getGoodsId, input.getGoodsId())
                .set(StockAdjust::getBatchNo, input.getBatchNo())
                .set(StockAdjust::getQty, input.getQty())
                .set(StockAdjust::getReason, input.getReason())
                .set(StockAdjust::getRemark, input.getRemark()));
        if (rows != 1) throw invalid("调整单状态已变化，请刷新后重试");
        return rows;
    }

    @Override
    @Transactional
    public int deleteStockAdjustByAdjustIds(Long[] adjustIds) {
        if (adjustIds == null || adjustIds.length == 0 || adjustIds.length > 1000) {
            throw invalid("调整单ID必须包含1到1000个正整数");
        }
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        for (Long id : adjustIds) { checkId(id); ids.add(id); }
        for (Long id : ids) {
            StockAdjust record = stockAdjustMapper.selectById(id);
            if (record == null) throw new StockAdjustException(BaseCode.STOCK_ADJUST_NOT_FOUND);
            if (!Integer.valueOf(0).equals(record.getStatus())) throw invalid("只有草稿调整单可以删除");
        }
        int deleted = 0;
        for (Long id : ids) {
            int rows = stockAdjustMapper.delete(Wrappers.<StockAdjust>lambdaQuery()
                    .eq(StockAdjust::getAdjustId, id).eq(StockAdjust::getStatus, 0));
            if (rows != 1) throw invalid("调整单状态已变化，请刷新后重试");
            deleted += rows;
        }
        return deleted;
    }

    @Override public int submitStockAdjust(Long id) { return changeStatus(id, 1, "提交审核", 0); }
    @Override public int auditStockAdjust(Long id) { return changeStatus(id, 2, "审核通过", 1); }
    @Override public int rejectStockAdjust(Long id) { return changeStatus(id, 0, "驳回", 1); }
    @Override public int cancelStockAdjust(Long id) { return changeStatus(id, 4, "取消", 0, 1); }

    private int changeStatus(Long id, int target, String operation, int... allowed) {
        checkId(id);
        StockAdjust record = stockAdjustMapper.selectById(id);
        if (record == null) throw new StockAdjustException(BaseCode.STOCK_ADJUST_NOT_FOUND);
        if (record.getStatus() == null || Arrays.stream(allowed).noneMatch(s -> s == record.getStatus())) {
            throw invalid("当前状态不能" + operation);
        }
        int rows = stockAdjustMapper.update(null, Wrappers.<StockAdjust>lambdaUpdate()
                .eq(StockAdjust::getAdjustId, id)
                .in(StockAdjust::getStatus, Arrays.stream(allowed).boxed().toList())
                .set(StockAdjust::getStatus, target));
        if (rows != 1) throw invalid("调整单状态已变化，请刷新后重试");
        return rows;
    }

    @Override
    @Transactional
    public int executeStockAdjust(Long id) {
        checkId(id);
        StockAdjust record = stockAdjustMapper.selectById(id);
        if (record == null) throw new StockAdjustException(BaseCode.STOCK_ADJUST_NOT_FOUND);
        if (!Integer.valueOf(2).equals(record.getStatus())) throw invalid("只有已审核调整单可以执行");
        validateEditable(record);
        if (record.getAdjustNo() == null || record.getAdjustNo().isBlank()) throw invalid("调整单号无效");
        // 抢占状态；库存和流水与状态在同一个事务中提交。
        int rows = stockAdjustMapper.update(null, Wrappers.<StockAdjust>lambdaUpdate()
                .eq(StockAdjust::getAdjustId, id).eq(StockAdjust::getStatus, 2)
                .set(StockAdjust::getStatus, 3));
        if (rows != 1) throw invalid("调整单状态已变化，请刷新后重试");
        int qty = record.getQty();
        int changed = qty > 0
                ? inventoryMapper.addStockInQty(record.getWarehouseId(), record.getLocationId(),
                        record.getGoodsId(), record.getBatchNo(), qty)
                : inventoryMapper.subtractStockOutQty(record.getWarehouseId(), record.getLocationId(),
                        record.getGoodsId(), record.getBatchNo(), -qty);
        if (qty < 0 && changed != 1) throw invalid("可用库存不足或库存记录不存在");
        if (qty > 0 && changed < 1) throw new IllegalStateException("实时库存写入失败");
        Inventory inventory = inventoryMapper.selectByKeyForUpdate(record.getWarehouseId(),
                record.getLocationId(), record.getGoodsId(), record.getBatchNo());
        if (inventory == null || inventory.getQty() == null) throw new IllegalStateException("实时库存数量异常");
        int beforeQty = Math.subtractExact(inventory.getQty(), qty);
        if (beforeQty < 0) throw new IllegalStateException("实时库存数量异常");
        InventoryLog log = new InventoryLog();
        log.setBizType(3);
        log.setBizNo(record.getAdjustNo());
        log.setWarehouseId(record.getWarehouseId());
        log.setLocationId(record.getLocationId());
        log.setGoodsId(record.getGoodsId());
        log.setBatchNo(record.getBatchNo());
        log.setBeforeQty(beforeQty);
        log.setChangeQty(qty);
        log.setAfterQty(inventory.getQty());
        if (inventoryLogMapper.insert(log) != 1) throw new IllegalStateException("库存流水写入失败");
        return rows;
    }

    private void validateEditable(StockAdjust record) {
        if (record == null) throw invalid("调整单不能为空");
        Integer type = record.getAdjustType();
        if (type == null || type < 1 || type > 6) throw invalid("调整类型必须为1到6");
        Integer qty = record.getQty();
        if (qty == null || qty == 0 || qty == Integer.MIN_VALUE) throw invalid("调整数量必须为非零整数");
        if (((type == 1 || type == 5) && qty > 0) || ((type == 2 || type == 3 || type == 4) && qty < 0)) {
            throw invalid("调整数量的正负号与调整类型不符");
        }
        if (record.getWarehouseId() == null || record.getWarehouseId() <= 0
                || warehouseMapper.selectById(record.getWarehouseId()) == null) throw invalid("调整仓库不存在");
        Location location = record.getLocationId() == null || record.getLocationId() <= 0
                ? null : locationMapper.selectById(record.getLocationId());
        if (location == null) throw invalid("调整库位不存在");
        Area area = location.getAreaId() == null ? null : areaMapper.selectById(location.getAreaId());
        if (area == null || !record.getWarehouseId().equals(area.getWarehouseId())) {
            throw invalid("调整库位不属于所选仓库");
        }
        if (record.getGoodsId() == null || record.getGoodsId() <= 0
                || goodsMapper.selectById(record.getGoodsId()) == null) throw invalid("调整商品不存在");
        if (record.getBatchNo() != null && record.getBatchNo().length() > 50) throw invalid("批次号不能超过50个字符");
        if (record.getReason() != null && record.getReason().length() > 500) throw invalid("调整原因不能超过500个字符");
        if (record.getRemark() != null && record.getRemark().length() > 500) throw invalid("备注不能超过500个字符");
        if (record.getBatchNo() == null) record.setBatchNo("");
    }

    private void copyEditable(StockAdjust input, StockAdjust target) {
        target.setAdjustType(input.getAdjustType());
        target.setWarehouseId(input.getWarehouseId());
        target.setLocationId(input.getLocationId());
        target.setGoodsId(input.getGoodsId());
        target.setBatchNo(input.getBatchNo());
        target.setQty(input.getQty());
        target.setReason(input.getReason());
        target.setRemark(input.getRemark());
    }

    private void checkId(Long id) {
        if (id == null || id <= 0) throw invalid("调整单ID必须为正整数");
    }

    private StockAdjustException invalid(String message) {
        return new StockAdjustException(BaseCode.INVALID_ARGUMENT, message);
    }
}
