package org.example.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.example.entity.Area;
import org.example.entity.Inventory;
import org.example.entity.InventoryLog;
import org.example.entity.Location;
import org.example.entity.StockMove;
import org.example.enums.BaseCode;
import org.example.exception.StockMoveException;
import org.example.mapper.AreaMapper;
import org.example.mapper.GoodsMapper;
import org.example.mapper.InventoryLogMapper;
import org.example.mapper.InventoryMapper;
import org.example.mapper.LocationMapper;
import org.example.mapper.StockMoveMapper;
import org.example.mapper.WarehouseMapper;
import org.example.service.StockMoveService;
import org.example.utils.SecurityUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Locale;

/** 移库单业务及实时库存变动。 */
@Service
@RequiredArgsConstructor
public class StockMoveServiceImpl implements StockMoveService {
    private final StockMoveMapper stockMoveMapper;
    private final WarehouseMapper warehouseMapper;
    private final AreaMapper areaMapper;
    private final LocationMapper locationMapper;
    private final GoodsMapper goodsMapper;
    private final InventoryMapper inventoryMapper;
    private final InventoryLogMapper inventoryLogMapper;
    private final SecurityUtils securityUtils;

    @Override
    public Page<StockMove> selectStockMoveList(Page<StockMove> page, StockMove filter) {
        if (page == null || page.getCurrent() < 1 || page.getSize() < 1 || page.getSize() > 100) {
            throw invalid("分页参数无效，pageSize必须为1到100");
        }
        return stockMoveMapper.selectStockMoveList(page, filter);
    }

    @Override
    public StockMove selectStockMoveByMoveId(Long moveId) {
        checkId(moveId);
        StockMove record = stockMoveMapper.selectStockMoveByMoveId(moveId);
        if (record == null) throw new StockMoveException(BaseCode.STOCK_MOVE_NOT_FOUND);
        return record;
    }

    @Override
    @Transactional
    public int insertStockMove(StockMove input) {
        validateEditable(input);
        String prefix = "YK" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String maxNo = stockMoveMapper.selectStockMoveMaxNo(prefix);
        int sequence = 1;
        if (maxNo != null) {
            if (!maxNo.matches(prefix + "\\d{4}")) throw invalid("已有移库单号格式错误");
            sequence = Integer.parseInt(maxNo.substring(prefix.length())) + 1;
        }
        if (sequence > 9999) throw invalid("当天移库单流水号已用尽");
        StockMove record = new StockMove();
        record.setMoveNo(prefix + String.format(Locale.ROOT, "%04d", sequence));
        copyEditable(input, record);
        record.setStatus(0);
        record.setCreateBy(securityUtils.getCurrentUsername());
        if (record.getCreateBy().length() > 50) throw invalid("制单人名称不能超过50个字符");
        try {
            return stockMoveMapper.insert(record);
        } catch (DuplicateKeyException ex) {
            throw invalid("移库单号已被使用，请重试");
        }
    }

    @Override
    @Transactional
    public int updateStockMove(StockMove input) {
        if (input == null) throw invalid("移库单不能为空");
        checkId(input.getMoveId());
        StockMove current = stockMoveMapper.selectById(input.getMoveId());
        if (current == null) throw new StockMoveException(BaseCode.STOCK_MOVE_NOT_FOUND);
        if (!Integer.valueOf(0).equals(current.getStatus())) throw invalid("只有待移库单可以修改");
        validateEditable(input);
        int rows = stockMoveMapper.update(null, Wrappers.<StockMove>lambdaUpdate()
                .eq(StockMove::getMoveId, input.getMoveId()).eq(StockMove::getStatus, 0)
                .set(StockMove::getWarehouseId, input.getWarehouseId())
                .set(StockMove::getGoodsId, input.getGoodsId())
                .set(StockMove::getBatchNo, input.getBatchNo())
                .set(StockMove::getFromLocationId, input.getFromLocationId())
                .set(StockMove::getToLocationId, input.getToLocationId())
                .set(StockMove::getQty, input.getQty())
                .set(StockMove::getRemark, input.getRemark()));
        if (rows != 1) throw invalid("移库单状态已变化，请刷新后重试");
        return rows;
    }

    @Override
    @Transactional
    public int deleteStockMoveByMoveIds(Long[] moveIds) {
        if (moveIds == null || moveIds.length == 0 || moveIds.length > 1000) {
            throw invalid("移库单ID必须包含1到1000个正整数");
        }
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        for (Long id : moveIds) { checkId(id); ids.add(id); }
        for (Long id : ids) {
            StockMove record = stockMoveMapper.selectById(id);
            if (record == null) throw new StockMoveException(BaseCode.STOCK_MOVE_NOT_FOUND);
            if (!Integer.valueOf(0).equals(record.getStatus())) throw invalid("只有待移库单可以删除");
        }
        int deleted = 0;
        for (Long id : ids) {
            int rows = stockMoveMapper.delete(Wrappers.<StockMove>lambdaQuery()
                    .eq(StockMove::getMoveId, id).eq(StockMove::getStatus, 0));
            if (rows != 1) throw invalid("移库单状态已变化，请刷新后重试");
            deleted += rows;
        }
        return deleted;
    }

    @Override
    public int cancelStockMove(Long moveId) {
        checkId(moveId);
        StockMove record = stockMoveMapper.selectById(moveId);
        if (record == null) throw new StockMoveException(BaseCode.STOCK_MOVE_NOT_FOUND);
        if (!Integer.valueOf(0).equals(record.getStatus())) throw invalid("只有待移库单可以取消");
        int rows = stockMoveMapper.update(null, Wrappers.<StockMove>lambdaUpdate()
                .eq(StockMove::getMoveId, moveId).eq(StockMove::getStatus, 0)
                .set(StockMove::getStatus, 2));
        if (rows != 1) throw invalid("移库单状态已变化，请刷新后重试");
        return rows;
    }

    @Override
    @Transactional
    public int executeStockMove(Long moveId) {
        checkId(moveId);
        StockMove record = stockMoveMapper.selectById(moveId);
        if (record == null) throw new StockMoveException(BaseCode.STOCK_MOVE_NOT_FOUND);
        if (!Integer.valueOf(0).equals(record.getStatus())) throw invalid("只有待移库单可以执行");
        validateEditable(record);
        if (record.getMoveNo() == null || record.getMoveNo().isBlank()) throw invalid("移库单号无效");

        // 状态、源和目标库存、两条流水在同一个事务中提交，任一步失败全部回滚。
        int rows = stockMoveMapper.update(null, Wrappers.<StockMove>lambdaUpdate()
                .eq(StockMove::getMoveId, moveId).eq(StockMove::getStatus, 0)
                .set(StockMove::getStatus, 1));
        if (rows != 1) throw invalid("移库单状态已变化，请刷新后重试");

        Long warehouseId = record.getWarehouseId();
        Long goodsId = record.getGoodsId();
        String batchNo = record.getBatchNo();
        int qty = record.getQty();
        if (inventoryMapper.subtractStockOutQty(warehouseId, record.getFromLocationId(), goodsId, batchNo, qty) != 1) {
            throw invalid("源库位可用库存不足或库存记录不存在");
        }
        int added = inventoryMapper.addStockInQty(warehouseId, record.getToLocationId(), goodsId, batchNo, qty);
        if (added < 1) throw new IllegalStateException("目标库位库存写入失败");

        Inventory source = inventoryMapper.selectByKeyForUpdate(warehouseId, record.getFromLocationId(), goodsId, batchNo);
        Inventory destination = inventoryMapper.selectByKeyForUpdate(warehouseId, record.getToLocationId(), goodsId, batchNo);
        if (source == null || source.getQty() == null || destination == null || destination.getQty() == null) {
            throw new IllegalStateException("移库后实时库存数量异常");
        }
        int sourceBefore = Math.addExact(source.getQty(), qty);
        int destinationBefore = Math.subtractExact(destination.getQty(), qty);
        if (destinationBefore < 0) throw new IllegalStateException("移库后实时库存数量异常");
        writeLog(record, record.getFromLocationId(), sourceBefore, -qty, source.getQty());
        writeLog(record, record.getToLocationId(), destinationBefore, qty, destination.getQty());
        return rows;
    }

    private void writeLog(StockMove record, Long locationId, int before, int change, int after) {
        InventoryLog log = new InventoryLog();
        log.setBizType(4);
        log.setBizNo(record.getMoveNo());
        log.setWarehouseId(record.getWarehouseId());
        log.setLocationId(locationId);
        log.setGoodsId(record.getGoodsId());
        log.setBatchNo(record.getBatchNo());
        log.setBeforeQty(before);
        log.setChangeQty(change);
        log.setAfterQty(after);
        if (inventoryLogMapper.insert(log) != 1) throw new IllegalStateException("移库流水写入失败");
    }

    private void validateEditable(StockMove record) {
        if (record == null) throw invalid("移库单不能为空");
        if (record.getQty() == null || record.getQty() <= 0) throw invalid("移库数量必须为正整数");
        if (record.getWarehouseId() == null || record.getWarehouseId() <= 0
                || warehouseMapper.selectById(record.getWarehouseId()) == null) throw invalid("移库仓库不存在");
        if (record.getGoodsId() == null || record.getGoodsId() <= 0
                || goodsMapper.selectById(record.getGoodsId()) == null) throw invalid("移库商品不存在");
        if (record.getFromLocationId() == null || record.getToLocationId() == null
                || record.getFromLocationId() <= 0 || record.getToLocationId() <= 0) throw invalid("移库库位不存在");
        if (record.getFromLocationId().equals(record.getToLocationId())) throw invalid("源库位和目标库位不能相同");
        validateLocation(record.getFromLocationId(), record.getWarehouseId(), "源库位");
        validateLocation(record.getToLocationId(), record.getWarehouseId(), "目标库位");
        if (record.getBatchNo() != null && record.getBatchNo().length() > 50) throw invalid("批次号不能超过50个字符");
        if (record.getRemark() != null && record.getRemark().length() > 500) throw invalid("备注不能超过500个字符");
        if (record.getBatchNo() == null) record.setBatchNo("");
    }

    private void validateLocation(Long locationId, Long warehouseId, String label) {
        Location location = locationMapper.selectById(locationId);
        if (location == null) throw invalid(label + "不存在");
        Area area = location.getAreaId() == null ? null : areaMapper.selectById(location.getAreaId());
        if (area == null || !warehouseId.equals(area.getWarehouseId())) throw invalid(label + "不属于所选仓库");
    }

    private void copyEditable(StockMove input, StockMove target) {
        target.setWarehouseId(input.getWarehouseId());
        target.setGoodsId(input.getGoodsId());
        target.setBatchNo(input.getBatchNo());
        target.setFromLocationId(input.getFromLocationId());
        target.setToLocationId(input.getToLocationId());
        target.setQty(input.getQty());
        target.setRemark(input.getRemark());
    }

    private void checkId(Long id) {
        if (id == null || id <= 0) throw invalid("移库单ID必须为正整数");
    }

    private StockMoveException invalid(String message) {
        return new StockMoveException(BaseCode.INVALID_ARGUMENT, message);
    }
}
