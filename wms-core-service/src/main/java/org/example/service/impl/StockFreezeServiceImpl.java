package org.example.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.example.entity.Area;
import org.example.entity.Location;
import org.example.entity.StockFreeze;
import org.example.enums.BaseCode;
import org.example.exception.StockFreezeException;
import org.example.mapper.AreaMapper;
import org.example.mapper.GoodsMapper;
import org.example.mapper.InventoryMapper;
import org.example.mapper.LocationMapper;
import org.example.mapper.StockFreezeMapper;
import org.example.mapper.WarehouseMapper;
import org.example.service.StockFreezeService;
import org.example.utils.SecurityUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** 冻结记录与实时库存的事务编排。 */
@Service
@RequiredArgsConstructor
public class StockFreezeServiceImpl implements StockFreezeService {
    private final StockFreezeMapper stockFreezeMapper;
    private final WarehouseMapper warehouseMapper;
    private final AreaMapper areaMapper;
    private final LocationMapper locationMapper;
    private final GoodsMapper goodsMapper;
    private final InventoryMapper inventoryMapper;
    private final SecurityUtils securityUtils;

    @Override
    public Page<StockFreeze> selectStockFreezeList(Page<StockFreeze> page, StockFreeze filter) {
        if (page == null || page.getCurrent() < 1 || page.getSize() < 1 || page.getSize() > 100) {
            throw invalid("分页参数无效，pageSize必须为1到100");
        }
        return stockFreezeMapper.selectStockFreezeList(page, filter);
    }

    @Override
    public StockFreeze selectStockFreezeByFreezeId(Long freezeId) {
        checkId(freezeId);
        StockFreeze record = stockFreezeMapper.selectStockFreezeByFreezeId(freezeId);
        if (record == null) throw new StockFreezeException(BaseCode.STOCK_FREEZE_NOT_FOUND);
        return record;
    }

    @Override
    @Transactional
    public int insertStockFreeze(StockFreeze input) {
        validateCreation(input);
        String prefix = "DJ" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String maxNo = stockFreezeMapper.selectStockFreezeMaxNo(prefix);
        int sequence = 1;
        if (maxNo != null) {
            if (!maxNo.matches(prefix + "\\d{4}")) throw invalid("已有冻结单号格式错误");
            sequence = Integer.parseInt(maxNo.substring(prefix.length())) + 1;
        }
        if (sequence > 9999) throw invalid("当天冻结单流水号已用尽");

        StockFreeze record = new StockFreeze();
        record.setFreezeNo(prefix + String.format(Locale.ROOT, "%04d", sequence));
        record.setWarehouseId(input.getWarehouseId());
        record.setLocationId(input.getLocationId());
        record.setGoodsId(input.getGoodsId());
        record.setBatchNo(input.getBatchNo() == null ? "" : input.getBatchNo());
        record.setQty(input.getQty());
        record.setUnfreezeQty(0);
        record.setFreezeType(input.getFreezeType());
        record.setReason(input.getReason());
        record.setStatus(0);
        record.setCreateBy(currentUsername());
        record.setRemark(input.getRemark());

        if (inventoryMapper.addFrozenQty(record.getWarehouseId(), record.getLocationId(),
                record.getGoodsId(), record.getBatchNo(), record.getQty()) != 1) {
            throw invalid("可用库存不足或库存记录不存在");
        }
        try {
            if (stockFreezeMapper.insert(record) != 1) {
                throw new IllegalStateException("冻结记录写入失败");
            }
        } catch (DuplicateKeyException ex) {
            throw invalid("冻结单号已被使用，请重试");
        }
        return 1;
    }

    @Override
    @Transactional
    public int unfreezeStockFreeze(StockFreeze input) {
        if (input == null) throw invalid("解冻请求不能为空");
        checkId(input.getFreezeId());
        Integer qty = input.getThisUnfreezeQty();
        if (qty == null || qty <= 0) throw invalid("本次解冻数量必须为正整数");
        StockFreeze record = stockFreezeMapper.selectStockFreezeByFreezeIdForUpdate(input.getFreezeId());
        if (record == null) throw new StockFreezeException(BaseCode.STOCK_FREEZE_NOT_FOUND);
        if (!Integer.valueOf(0).equals(record.getStatus())) throw invalid("冻结记录已全部解冻");
        if (record.getQty() == null || record.getQty() <= 0 || record.getUnfreezeQty() == null
                || record.getUnfreezeQty() < 0 || record.getUnfreezeQty() >= record.getQty()) {
            throw invalid("冻结记录数量异常");
        }
        if (qty > record.getQty() - record.getUnfreezeQty()) {
            throw invalid("本次解冻数量超过剩余冻结数量");
        }
        String username = currentUsername();
        if (inventoryMapper.subtractFrozenQty(record.getWarehouseId(), record.getLocationId(),
                record.getGoodsId(), record.getBatchNo(), qty) != 1) {
            throw invalid("库存冻结数量不足或库存记录不存在");
        }
        int updatedQty = record.getUnfreezeQty() + qty;
        int rows = stockFreezeMapper.update(null, Wrappers.<StockFreeze>lambdaUpdate()
                .eq(StockFreeze::getFreezeId, record.getFreezeId())
                .eq(StockFreeze::getStatus, 0)
                .eq(StockFreeze::getUnfreezeQty, record.getUnfreezeQty())
                .set(StockFreeze::getUnfreezeQty, updatedQty)
                .set(StockFreeze::getStatus, updatedQty == record.getQty() ? 1 : 0)
                .set(StockFreeze::getUnfreezeBy, username)
                .set(StockFreeze::getUnfreezeTime, LocalDateTime.now()));
        if (rows != 1) throw invalid("冻结记录状态已变化，请刷新后重试");
        return rows;
    }

    private void validateCreation(StockFreeze record) {
        if (record == null) throw invalid("冻结记录不能为空");
        if (record.getQty() == null || record.getQty() <= 0) throw invalid("冻结数量必须为正整数");
        if (record.getFreezeType() == null || record.getFreezeType() < 1 || record.getFreezeType() > 4) {
            throw invalid("冻结类型无效");
        }
        if (record.getWarehouseId() == null || record.getWarehouseId() <= 0
                || warehouseMapper.selectById(record.getWarehouseId()) == null) throw invalid("冻结仓库不存在");
        if (record.getGoodsId() == null || record.getGoodsId() <= 0
                || goodsMapper.selectById(record.getGoodsId()) == null) throw invalid("冻结商品不存在");
        if (record.getLocationId() == null || record.getLocationId() <= 0) throw invalid("冻结库位不存在");
        Location location = locationMapper.selectById(record.getLocationId());
        if (location == null) throw invalid("冻结库位不存在");
        Area area = location.getAreaId() == null ? null : areaMapper.selectById(location.getAreaId());
        if (area == null || !record.getWarehouseId().equals(area.getWarehouseId())) {
            throw invalid("冻结库位不属于所选仓库");
        }
        if (record.getBatchNo() != null && record.getBatchNo().length() > 50) throw invalid("批次号不能超过50个字符");
        if (record.getReason() != null && record.getReason().length() > 500) throw invalid("冻结原因不能超过500个字符");
        if (record.getRemark() != null && record.getRemark().length() > 500) throw invalid("备注不能超过500个字符");
    }

    private String currentUsername() {
        String username = securityUtils.getCurrentUsername();
        if (username == null || username.isBlank() || username.length() > 50) {
            throw invalid("操作人名称无效");
        }
        return username;
    }

    private void checkId(Long id) {
        if (id == null || id <= 0) throw invalid("冻结记录ID必须为正整数");
    }

    private StockFreezeException invalid(String message) {
        return new StockFreezeException(BaseCode.INVALID_ARGUMENT, message);
    }
}
