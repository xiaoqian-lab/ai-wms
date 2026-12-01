package org.example.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.example.entity.StockOut;
import org.example.entity.StockOutItem;
import org.example.entity.Location;
import org.example.entity.Area;
import org.example.entity.Inventory;
import org.example.entity.InventoryLog;
import org.example.enums.BaseCode;
import org.example.exception.StockOutException;
import org.example.mapper.*;
import org.example.service.StockOutService;
import org.example.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * 出库单 业务实现
 */
@Service
@RequiredArgsConstructor
public class StockOutServiceImpl implements StockOutService {

    private final StockOutMapper stockOutMapper;
    private final StockOutItemMapper stockOutItemMapper;
    private final WarehouseMapper warehouseMapper;
    private final SupplierMapper supplierMapper;
    private final CustomerMapper customerMapper;
    private final GoodsMapper goodsMapper;
    private final LocationMapper locationMapper;
    private final AreaMapper areaMapper;
    private final InventoryLogMapper inventoryLogMapper;
    private final InventoryMapper inventoryMapper;
    private final SecurityUtils securityUtils;

    /**
     * 分页查询出库单。
     *
     * @param page    分页对象
     * @param stockOut 单号、类型、状态、仓库等筛选条件
     * @return 出库单分页结果
     */
    @Override
    public Page<StockOut> selectStockOutList(Page<StockOut> page, StockOut stockOut) {
        return stockOutMapper.selectStockOutList(page, stockOut);
    }

    /**
     * 查询出库单主单及全部明细。
     *
     * @param stockOutId 出库单ID
     * @return 出库单主单及明细
     */
    @Override
    public StockOut selectStockOutByStockOutId(Long stockOutId) {
        if (stockOutId == null || stockOutId <= 0) {
            throw new StockOutException(BaseCode.INVALID_ARGUMENT, "出库单ID必须为正整数");
        }
        StockOut stockOut = stockOutMapper.selectStockOutByStockOutId(stockOutId);
        if (stockOut == null) throw new StockOutException(BaseCode.STOCK_OUT_NOT_FOUND);
        stockOut.setItems(stockOutItemMapper.selectItemByStockOutId(stockOutId));
        return stockOut;
    }

    /**
     * 新增草稿出库单及明细。
     *
     * @param stockOut 出库单及明细数据
     * @return 受影响行数
     */
    @Override
    @Transactional
    public int insertStockOut(StockOut stockOut) {
        int totalQty = checkStockOut(stockOut);
        // 生成出库单号
        String prefix = "CK" + new SimpleDateFormat("yyyyMMdd").format(new Date());
        // 取当天最大流水，首单从 0001 开始
        String maxNo = stockOutMapper.selectStockOutMaxNo(prefix);
        int nextSequence = 1;
        if (maxNo != null) {
            if (!maxNo.matches(prefix + "\\d{4}")) {
                throw new StockOutException(BaseCode.INVALID_ARGUMENT, "已有出库单号格式错误：" + maxNo);
            }
            nextSequence = Integer.parseInt(maxNo.substring(prefix.length())) + 1;
        }
        if (nextSequence > 9999) {
            throw new StockOutException(BaseCode.INVALID_ARGUMENT, "当天出库单流水号已用尽");
        }
        stockOut.setStockOutNo(prefix + String.format(Locale.ROOT, "%04d", nextSequence));
        stockOut.setTotalQty(totalQty);
        stockOut.setStatus(0);
        stockOut.setCreateBy(securityUtils.getCurrentUsername());

        // 先保存主单
        int rows = stockOutMapper.insert(stockOut);
        Long stockOutId = stockOut.getStockOutId();
        if (rows != 1 || stockOutId == null) {
            throw new IllegalStateException("出库单主单保存失败");
        }

        for (StockOutItem item : stockOut.getItems()) {
            item.setItemId(null);
            item.setStockOutId(stockOutId);
            if (stockOutItemMapper.insert(item) != 1) {
                throw new IllegalStateException("出库单明细保存失败");
            }
            rows++;
        }
        return rows;
    }

    /**
     * 修改草稿出库单及明细。
     *
     * @param stockOut 出库单及明细数据
     * @return 受影响行数
     */
    @Override
    @Transactional
    public int updateStockOut(StockOut stockOut) {
        if (stockOut == null || stockOut.getStockOutId() == null || stockOut.getStockOutId() <= 0) {
            throw invalid("出库单ID必须为正整数");
        }
        StockOut stock = stockOutMapper.selectById(stockOut.getStockOutId());
        if (stock == null) {
            throw new StockOutException(BaseCode.STOCK_OUT_NOT_FOUND);
        }
        if (!Integer.valueOf(0).equals(stock.getStatus())) {
            throw invalid("只有草稿出库单可以修改");
        }

        int totalQty = checkStockOut(stockOut);
        Long stockOutId = stockOut.getStockOutId();
        // 只更新草稿的可编辑字段；单号、状态、制单人与创建时间保留原值。
        int rows = stockOutMapper.update(null, Wrappers.<StockOut>lambdaUpdate()
                .eq(StockOut::getStockOutId, stockOutId)
                .eq(StockOut::getStatus, 0)
                .set(StockOut::getOutType, stockOut.getOutType())
                .set(StockOut::getBizId, stockOut.getBizId())
                .set(StockOut::getWarehouseId, stockOut.getWarehouseId())
                .set(StockOut::getTotalQty, totalQty)
                .set(StockOut::getRemark, stockOut.getRemark()));
        if (rows != 1) {
            throw invalid("出库单已不再是草稿，请刷新后重试");
        }

        rows += stockOutItemMapper.deleteByStockOutIdInt(stockOutId);
        for (StockOutItem item : stockOut.getItems()) {
            item.setItemId(null);
            item.setStockOutId(stockOutId);
            if (stockOutItemMapper.insert(item) != 1) {
                throw new IllegalStateException("出库单明细保存失败");
            }
            rows++;
        }
        return rows;
    }

    /**
     * 批量删除草稿出库单及明细。
     *
     * @param stockOutIds 出库单ID数组
     * @return 删除的出库单数量
     */
    @Override
    @Transactional
    public int deleteStockOutByStockOutIds(Long[] stockOutIds) {
        if (stockOutIds == null || stockOutIds.length == 0 || stockOutIds.length > 1000) {
            throw invalid("出库单ID必须包含1到1000个正整数");
        }
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        for (Long id : stockOutIds) {
            if (id == null || id <= 0) throw invalid("出库单ID必须为正整数");
            ids.add(id);
        }

        // 先校验整批数据，任何一张不满足条件都不能开始删除。
        for (Long id : ids) {
            StockOut stockOut = stockOutMapper.selectById(id);
            if (stockOut == null) throw new StockOutException(BaseCode.STOCK_OUT_NOT_FOUND);
            if (!Integer.valueOf(0).equals(stockOut.getStatus())) {
                throw invalid("只有草稿出库单可以删除");
            }
        }

        int deleted = 0;
        for (Long id : ids) {
            stockOutItemMapper.deleteByStockOutIdInt(id);
            int rows = stockOutMapper.delete(Wrappers.<StockOut>lambdaQuery()
                    .eq(StockOut::getStockOutId, id)
                    .eq(StockOut::getStatus, 0));
            if (rows != 1) {
                throw invalid("出库单状态已变化，请刷新后重试");
            }
            deleted += rows;
        }
        return deleted;
    }

    /**
     * 提交审核：草稿(0)转待审核(1)。
     *
     * @param stockOutId 出库单ID
     * @return 受影响行数
     */
    @Override
    public int submitStockOut(Long stockOutId) {
        return changeStatus(stockOutId, 1, "提交审核", 0);
    }

    /**
     * 审核通过：待审核(1)转已审核(2)。
     *
     * @param stockOutId 出库单ID
     * @return 受影响行数
     */
    @Override
    public int auditStockOut(Long stockOutId) {
        return changeStatus(stockOutId, 2, "审核通过", 1);
    }

    /**
     * 驳回：待审核(1)转草稿(0)。
     *
     * @param stockOutId 出库单ID
     * @return 受影响行数
     */
    @Override
    public int rejectStockOut(Long stockOutId) {
        return changeStatus(stockOutId, 0, "驳回", 1);
    }

    /**
     * 取消：草稿或待审核转已取消(4)。
     *
     * @param stockOutId 出库单ID
     * @return 受影响行数
     */
    @Override
    public int cancelStockOut(Long stockOutId) {
        return changeStatus(stockOutId, 4, "取消", 0, 1);
    }

    /** 校验当前状态并按原状态条件更新，避免并发操作覆盖单据状态。 */
    private int changeStatus(Long stockOutId, int targetStatus, String operation, int... allowedStatuses) {
        if (stockOutId == null || stockOutId <= 0) {
            throw invalid("出库单ID必须为正整数");
        }
        StockOut stockOut = stockOutMapper.selectById(stockOutId);
        if (stockOut == null) throw new StockOutException(BaseCode.STOCK_OUT_NOT_FOUND);
        if (stockOut.getStatus() == null || Arrays.stream(allowedStatuses)
                .noneMatch(status -> status == stockOut.getStatus())) {
            throw invalid("当前状态不能" + operation);
        }
        int rows = stockOutMapper.update(null, Wrappers.<StockOut>lambdaUpdate()
                .eq(StockOut::getStockOutId, stockOutId)
                .in(StockOut::getStatus, Arrays.stream(allowedStatuses).boxed().toList())
                .set(StockOut::getStatus, targetStatus));
        if (rows != 1) throw invalid("出库单状态已变化，请刷新后重试");
        return rows;
    }

    /**
     * 执行出库：已审核(2)转已出库(3)，同步库存与流水。
     *
     * @param stockOutId 出库单ID
     * @return 受影响行数
     */
    @Override
    @Transactional
    public int executeStockOut(Long stockOutId) {
        if (stockOutId == null || stockOutId <= 0) throw invalid("出库单ID必须为正整数");
        StockOut stockOut = stockOutMapper.selectById(stockOutId);
        if (stockOut == null) throw new StockOutException(BaseCode.STOCK_OUT_NOT_FOUND);
        if (!Integer.valueOf(2).equals(stockOut.getStatus())) throw invalid("只有已审核出库单可以执行出库");
        if (stockOut.getWarehouseId() == null || stockOut.getWarehouseId() <= 0
                || stockOut.getStockOutNo() == null || stockOut.getStockOutNo().isBlank()) {
            throw invalid("出库单仓库或单号无效");
        }

        var items = stockOutItemMapper.selectItemByStockOutId(stockOutId);
        if (items == null || items.isEmpty()) throw invalid("出库单明细不能为空");
        int totalQty = 0;
        for (StockOutItem item : items) {
            if (item == null || item.getGoodsId() == null || item.getGoodsId() <= 0
                    || item.getLocationId() == null || item.getLocationId() <= 0
                    || item.getQty() == null || item.getQty() <= 0) {
                throw invalid("出库单明细数据无效");
            }
            if (item.getBatchNo() == null) item.setBatchNo("");
            try {
                totalQty = Math.addExact(totalQty, item.getQty());
            } catch (ArithmeticException ex) {
                throw invalid("出库总数量超出整数范围");
            }
        }
        if (!Integer.valueOf(totalQty).equals(stockOut.getTotalQty())) {
            throw invalid("出库单总数量与明细不一致");
        }

        // 先抢占单据状态；并发重复执行只能有一个事务成功。
        int rows = stockOutMapper.update(null, Wrappers.<StockOut>lambdaUpdate()
                .eq(StockOut::getStockOutId, stockOutId)
                .eq(StockOut::getStatus, 2)
                .set(StockOut::getStatus, 3));
        if (rows != 1) throw invalid("出库单状态已变化，请刷新后重试");

        // 按库存唯一键固定加锁顺序，降低不同出库单交叉更新时的死锁概率。
        var orderedItems = new ArrayList<>(items);
        orderedItems.sort(Comparator.comparing(StockOutItem::getLocationId)
                .thenComparing(StockOutItem::getGoodsId)
                .thenComparing(StockOutItem::getBatchNo));
        for (StockOutItem item : orderedItems) {
            int changed = inventoryMapper.subtractStockOutQty(stockOut.getWarehouseId(), item.getLocationId(),
                    item.getGoodsId(), item.getBatchNo(), item.getQty());
            if (changed != 1) throw invalid("可用库存不足或库存记录不存在");
            Inventory inventory = inventoryMapper.selectByKeyForUpdate(stockOut.getWarehouseId(),
                    item.getLocationId(), item.getGoodsId(), item.getBatchNo());
            if (inventory == null || inventory.getQty() == null || inventory.getQty() < 0) {
                throw new IllegalStateException("实时库存数量异常");
            }
            InventoryLog log = new InventoryLog();
            log.setBizType(2);
            log.setBizNo(stockOut.getStockOutNo());
            log.setWarehouseId(stockOut.getWarehouseId());
            log.setLocationId(item.getLocationId());
            log.setGoodsId(item.getGoodsId());
            log.setBatchNo(item.getBatchNo());
            log.setBeforeQty(inventory.getQty() + item.getQty());
            log.setChangeQty(-item.getQty());
            log.setAfterQty(inventory.getQty());
            if (inventoryLogMapper.insert(log) != 1) throw new IllegalStateException("库存流水写入失败");
        }
        return rows;
    }

    /**
     * 校验出库单主表与全部明细，返回明细的数量汇总。
     *
     * @param stockOut 待保存的出库单及明细
     * @return 明细出库数量之和
     */
    private int checkStockOut(StockOut stockOut) {
        if (stockOut == null) throw invalid("出库单不能为空");

        // 出库类型必填
        Integer outType = stockOut.getOutType();
        if (outType == null || outType < 1 || outType > 4) throw invalid("出库类型必须为1到4");

        Long warehouseId = stockOut.getWarehouseId();
        if (warehouseId == null || warehouseId <= 0 || warehouseMapper.selectById(warehouseId) == null) {
            throw invalid("出库仓库不存在");
        }

        Long bizId = stockOut.getBizId();
        if (outType == 1 && (bizId == null || bizId <= 0 || customerMapper.selectById(bizId) == null)) {
            throw invalid("销售出库必须选择有效客户");
        }
        if (outType == 2 && (bizId == null || bizId <= 0 || supplierMapper.selectById(bizId) == null)) {
            throw invalid("采购退货出库必须选择有效供应商");
        }
        if ((outType == 3 || outType == 4) && bizId != null) throw invalid("调拨或其他出库不能填写往来对象");
        if (stockOut.getItems() == null || stockOut.getItems().isEmpty()) throw invalid("出库单明细不能为空");
        if (stockOut.getRemark() != null && stockOut.getRemark().length() > 500) throw invalid("备注不能超过500个字符");

        int totalQty = 0;
        for (StockOutItem item : stockOut.getItems()) {
            if (item == null) throw invalid("出库单明细不能为空");
            if (item.getGoodsId() == null || item.getGoodsId() <= 0
                    || goodsMapper.selectById(item.getGoodsId()) == null) throw invalid("出库商品不存在");
            if (item.getQty() == null || item.getQty() <= 0) throw invalid("出库数量必须大于0");
            BigDecimal price = item.getPrice();
            if (price != null && (price.signum() < 0 || price.scale() > 2 || price.precision() - price.scale() > 10)) {
                throw invalid("出库单价必须是非负且不超过decimal(12,2)的数值");
            }
            if (item.getBatchNo() != null && item.getBatchNo().length() > 50) throw invalid("批次号不能超过50个字符");
            if (item.getBatchNo() == null) item.setBatchNo("");
            if (item.getProductionDate() != null && item.getExpireDate() != null
                    && item.getExpireDate().isBefore(item.getProductionDate()))
                throw invalid("失效日期不能早于生产日期");
            Long locationId = item.getLocationId();
            Location location = locationId == null || locationId <= 0 ? null : locationMapper.selectById(locationId);
            if (location == null) throw invalid("拣货库位不存在");
            Area area = location.getAreaId() == null ? null : areaMapper.selectById(location.getAreaId());
            if (area == null || !warehouseId.equals(area.getWarehouseId())) throw invalid("拣货库位不属于出库仓库");
            try {
                totalQty = Math.addExact(totalQty, item.getQty());
            } catch (ArithmeticException ex) {
                throw invalid("出库总数量超出整数范围");
            }
        }
        return totalQty;
    }

    private int updateStatus(Long stockOutId, Integer status) {
        StockOut stockOut = new StockOut();
        stockOut.setStockOutId(stockOutId);
        stockOut.setStatus(status);
        return stockOutMapper.updateById(stockOut);
    }

    private StockOutException invalid(String message) {
        return new StockOutException(BaseCode.INVALID_ARGUMENT, message);
    }
}
