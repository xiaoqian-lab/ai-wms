package org.example.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.example.entity.StockIn;
import org.example.entity.StockInItem;
import org.example.entity.Location;
import org.example.entity.Area;
import org.example.entity.Inventory;
import org.example.entity.InventoryLog;
import org.example.enums.BaseCode;
import org.example.exception.StockInException;
import org.example.mapper.*;
import org.example.service.StockInService;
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
 * 入库单 业务实现
 */
@Service
@RequiredArgsConstructor
public class StockInServiceImpl implements StockInService {

    private final StockInMapper stockInMapper;
    private final StockInItemMapper stockInItemMapper;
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
     * 分页查询入库单。
     *
     * @param page    分页对象
     * @param stockIn 单号、类型、状态、仓库等筛选条件
     * @return 入库单分页结果
     */
    @Override
    public Page<StockIn> selectStockInList(Page<StockIn> page, StockIn stockIn) {
        return stockInMapper.selectStockInList(page, stockIn);
    }

    /**
     * 查询入库单主单及全部明细。
     *
     * @param stockInId 入库单ID
     * @return 入库单主单及明细
     */
    @Override
    public StockIn selectStockInByStockInId(Long stockInId) {
        if (stockInId == null || stockInId <= 0) {
            throw new StockInException(BaseCode.INVALID_ARGUMENT, "入库单ID必须为正整数");
        }
        StockIn stockIn = stockInMapper.selectStockInByStockId(stockInId);
        if (stockIn == null) throw new StockInException(BaseCode.STOCK_IN_NOT_FOUND);
        stockIn.setItems(stockInItemMapper.selectItemByStockInId(stockInId));
        return stockIn;
    }

    /**
     * 新增草稿入库单及明细。
     *
     * @param stockIn 入库单及明细数据
     * @return 受影响行数
     */
    @Override
    @Transactional
    public int insertStockIn(StockIn stockIn) {
        int totalQty = checkStockIn(stockIn);
        // 生成入库单号
        String prefix = "RK" + new SimpleDateFormat("yyyyMMdd").format(new Date());
        // 取当天最大流水，首单从 0001 开始
        String maxNo = stockInMapper.selectStockInMaxNo(prefix);
        int nextSequence = 1;
        if (maxNo != null) {
            if (!maxNo.matches(prefix + "\\d{4}")) {
                throw new StockInException(BaseCode.INVALID_ARGUMENT, "已有入库单号格式错误：" + maxNo);
            }
            nextSequence = Integer.parseInt(maxNo.substring(prefix.length())) + 1;
        }
        if (nextSequence > 9999) {
            throw new StockInException(BaseCode.INVALID_ARGUMENT, "当天入库单流水号已用尽");
        }
        stockIn.setStockInNo(prefix + String.format(Locale.ROOT, "%04d", nextSequence));
        stockIn.setTotalQty(totalQty);
        stockIn.setStatus(0);
        stockIn.setCreateBy(securityUtils.getCurrentUsername());

        // 先保存主单
        int rows = stockInMapper.insert(stockIn);
        Long stockInId = stockIn.getStockInId();
        if (rows != 1 || stockInId == null) {
            throw new IllegalStateException("入库单主单保存失败");
        }

        for (StockInItem item : stockIn.getItems()) {
            item.setItemId(null);
            item.setStockInId(stockInId);
            if (stockInItemMapper.insert(item) != 1) {
                throw new IllegalStateException("入库单明细保存失败");
            }
            rows++;
        }
        return rows;
    }

    /**
     * 修改草稿入库单及明细。
     *
     * @param stockIn 入库单及明细数据
     * @return 受影响行数
     */
    @Override
    @Transactional
    public int updateStockIn(StockIn stockIn) {
        if (stockIn == null || stockIn.getStockInId() == null || stockIn.getStockInId() <= 0) {
            throw invalid("入库单ID必须为正整数");
        }
        StockIn stock = stockInMapper.selectById(stockIn.getStockInId());
        if (stock == null) {
            throw new StockInException(BaseCode.STOCK_IN_NOT_FOUND);
        }
        if (!Integer.valueOf(0).equals(stock.getStatus())) {
            throw invalid("只有草稿入库单可以修改");
        }

        int totalQty = checkStockIn(stockIn);
        Long stockInId = stockIn.getStockInId();
        // 只更新草稿的可编辑字段；单号、状态、制单人与创建时间保留原值。
        int rows = stockInMapper.update(null, Wrappers.<StockIn>lambdaUpdate()
                .eq(StockIn::getStockInId, stockInId)
                .eq(StockIn::getStatus, 0)
                .set(StockIn::getInType, stockIn.getInType())
                .set(StockIn::getBizId, stockIn.getBizId())
                .set(StockIn::getWarehouseId, stockIn.getWarehouseId())
                .set(StockIn::getTotalQty, totalQty)
                .set(StockIn::getRemark, stockIn.getRemark()));
        if (rows != 1) {
            throw invalid("入库单已不再是草稿，请刷新后重试");
        }

        rows += stockInItemMapper.deleteByStockInIdInt(stockInId);
        for (StockInItem item : stockIn.getItems()) {
            item.setItemId(null);
            item.setStockInId(stockInId);
            if (stockInItemMapper.insert(item) != 1) {
                throw new IllegalStateException("入库单明细保存失败");
            }
            rows++;
        }
        return rows;
    }

    /**
     * 批量删除草稿入库单及明细。
     *
     * @param stockInIds 入库单ID数组
     * @return 删除的入库单数量
     */
    @Override
    @Transactional
    public int deleteStockInByStockInIds(Long[] stockInIds) {
        if (stockInIds == null || stockInIds.length == 0 || stockInIds.length > 1000) {
            throw invalid("入库单ID必须包含1到1000个正整数");
        }
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        for (Long id : stockInIds) {
            if (id == null || id <= 0) throw invalid("入库单ID必须为正整数");
            ids.add(id);
        }

        // 先校验整批数据，任何一张不满足条件都不能开始删除。
        for (Long id : ids) {
            StockIn stockIn = stockInMapper.selectById(id);
            if (stockIn == null) throw new StockInException(BaseCode.STOCK_IN_NOT_FOUND);
            if (!Integer.valueOf(0).equals(stockIn.getStatus())) {
                throw invalid("只有草稿入库单可以删除");
            }
        }

        int deleted = 0;
        for (Long id : ids) {
            stockInItemMapper.deleteByStockInIdInt(id);
            int rows = stockInMapper.delete(Wrappers.<StockIn>lambdaQuery()
                    .eq(StockIn::getStockInId, id)
                    .eq(StockIn::getStatus, 0));
            if (rows != 1) {
                throw invalid("入库单状态已变化，请刷新后重试");
            }
            deleted += rows;
        }
        return deleted;
    }

    /**
     * 提交审核：草稿(0)转待审核(1)。
     *
     * @param stockInId 入库单ID
     * @return 受影响行数
     */
    @Override
    public int submitStockIn(Long stockInId) {
        return changeStatus(stockInId, 1, "提交审核", 0);
    }

    /**
     * 审核通过：待审核(1)转已审核(2)。
     *
     * @param stockInId 入库单ID
     * @return 受影响行数
     */
    @Override
    public int approveStockIn(Long stockInId) {
        return changeStatus(stockInId, 2, "审核通过", 1);
    }

    /**
     * 驳回：待审核(1)转草稿(0)。
     *
     * @param stockInId 入库单ID
     * @return 受影响行数
     */
    @Override
    public int rejectStockIn(Long stockInId) {
        return changeStatus(stockInId, 0, "驳回", 1);
    }

    /**
     * 取消：草稿或待审核转已取消(4)。
     *
     * @param stockInId 入库单ID
     * @return 受影响行数
     */
    @Override
    public int cancelStockIn(Long stockInId) {
        return changeStatus(stockInId, 4, "取消", 0, 1);
    }

    /** 校验当前状态并按原状态条件更新，避免并发操作覆盖单据状态。 */
    private int changeStatus(Long stockInId, int targetStatus, String operation, int... allowedStatuses) {
        if (stockInId == null || stockInId <= 0) {
            throw invalid("入库单ID必须为正整数");
        }
        StockIn stockIn = stockInMapper.selectById(stockInId);
        if (stockIn == null) throw new StockInException(BaseCode.STOCK_IN_NOT_FOUND);
        if (stockIn.getStatus() == null || Arrays.stream(allowedStatuses)
                .noneMatch(status -> status == stockIn.getStatus())) {
            throw invalid("当前状态不能" + operation);
        }
        int rows = stockInMapper.update(null, Wrappers.<StockIn>lambdaUpdate()
                .eq(StockIn::getStockInId, stockInId)
                .in(StockIn::getStatus, Arrays.stream(allowedStatuses).boxed().toList())
                .set(StockIn::getStatus, targetStatus));
        if (rows != 1) throw invalid("入库单状态已变化，请刷新后重试");
        return rows;
    }

    /**
     * 执行入库：已审核(2)转已入库(3)，同步库存与流水。
     *
     * @param stockInId 入库单ID
     * @return 受影响行数
     */
    @Override
    @Transactional
    public int executeStockIn(Long stockInId) {
        if (stockInId == null || stockInId <= 0) throw invalid("入库单ID必须为正整数");
        StockIn stockIn = stockInMapper.selectById(stockInId);
        if (stockIn == null) throw new StockInException(BaseCode.STOCK_IN_NOT_FOUND);
        if (!Integer.valueOf(2).equals(stockIn.getStatus())) throw invalid("只有已审核入库单可以执行入库");
        if (stockIn.getWarehouseId() == null || stockIn.getWarehouseId() <= 0
                || stockIn.getStockInNo() == null || stockIn.getStockInNo().isBlank()) {
            throw invalid("入库单仓库或单号无效");
        }

        var items = stockInItemMapper.selectItemByStockInId(stockInId);
        if (items == null || items.isEmpty()) throw invalid("入库单明细不能为空");
        int totalQty = 0;
        for (StockInItem item : items) {
            if (item == null || item.getGoodsId() == null || item.getGoodsId() <= 0
                    || item.getLocationId() == null || item.getLocationId() <= 0
                    || item.getQty() == null || item.getQty() <= 0) {
                throw invalid("入库单明细数据无效");
            }
            if (item.getBatchNo() == null) item.setBatchNo("");
            try {
                totalQty = Math.addExact(totalQty, item.getQty());
            } catch (ArithmeticException ex) {
                throw invalid("入库总数量超出整数范围");
            }
        }
        if (!Integer.valueOf(totalQty).equals(stockIn.getTotalQty())) {
            throw invalid("入库单总数量与明细不一致");
        }

        // 先抢占单据状态；并发重复执行只能有一个事务成功。
        int rows = stockInMapper.update(null, Wrappers.<StockIn>lambdaUpdate()
                .eq(StockIn::getStockInId, stockInId)
                .eq(StockIn::getStatus, 2)
                .set(StockIn::getStatus, 3));
        if (rows != 1) throw invalid("入库单状态已变化，请刷新后重试");

        // 按库存唯一键固定加锁顺序，降低不同入库单交叉更新时的死锁概率。
        var orderedItems = new ArrayList<>(items);
        orderedItems.sort(Comparator.comparing(StockInItem::getLocationId)
                .thenComparing(StockInItem::getGoodsId)
                .thenComparing(StockInItem::getBatchNo));
        for (StockInItem item : orderedItems) {
            int changed = inventoryMapper.addStockInQty(stockIn.getWarehouseId(), item.getLocationId(),
                    item.getGoodsId(), item.getBatchNo(), item.getQty());
            if (changed < 1) throw new IllegalStateException("实时库存写入失败");
            Inventory inventory = inventoryMapper.selectByKeyForUpdate(stockIn.getWarehouseId(),
                    item.getLocationId(), item.getGoodsId(), item.getBatchNo());
            if (inventory == null || inventory.getQty() == null || inventory.getQty() < item.getQty()) {
                throw new IllegalStateException("实时库存数量异常");
            }
            InventoryLog log = new InventoryLog();
            log.setBizType(1);
            log.setBizNo(stockIn.getStockInNo());
            log.setWarehouseId(stockIn.getWarehouseId());
            log.setLocationId(item.getLocationId());
            log.setGoodsId(item.getGoodsId());
            log.setBatchNo(item.getBatchNo());
            log.setBeforeQty(inventory.getQty() - item.getQty());
            log.setChangeQty(item.getQty());
            log.setAfterQty(inventory.getQty());
            if (inventoryLogMapper.insert(log) != 1) throw new IllegalStateException("库存流水写入失败");
        }
        return rows;
    }

    /**
     * 校验入库单主表与全部明细，返回明细的数量汇总。
     *
     * @param stockIn 待保存的入库单及明细
     * @return 明细入库数量之和
     */
    private int checkStockIn(StockIn stockIn) {
        if (stockIn == null) throw invalid("入库单不能为空");

        // 入库类型必填
        Integer inType = stockIn.getInType();
        if (inType == null || inType <= 0) throw invalid("入库类型必须为正整数");

        Long warehouseId = stockIn.getWarehouseId();
        if (warehouseId == null || warehouseId <= 0 || warehouseMapper.selectById(warehouseId) == null) {
            throw invalid("入库仓库不存在");
        }

        Long bizId = stockIn.getBizId();
        if (inType == 1 && (bizId == null || bizId <= 0 || supplierMapper.selectById(bizId) == null)) {
            throw invalid("采购入库必须选择有效供应商");
        }
        if (inType == 2 && (bizId == null || bizId <= 0 || customerMapper.selectById(bizId) == null)) {
            throw invalid("销售退货入库必须选择有效客户");
        }
        if ((inType == 3 || inType == 4) && bizId != null) throw invalid("调拨或其他入库不能填写往来对象");
        if (stockIn.getItems() == null || stockIn.getItems().isEmpty()) throw invalid("入库单明细不能为空");
        if (stockIn.getRemark() != null && stockIn.getRemark().length() > 500) throw invalid("备注不能超过500个字符");

        int totalQty = 0;
        for (StockInItem item : stockIn.getItems()) {
            if (item == null) throw invalid("入库单明细不能为空");
            if (item.getGoodsId() == null || item.getGoodsId() <= 0
                    || goodsMapper.selectById(item.getGoodsId()) == null) throw invalid("入库商品不存在");
            if (item.getQty() == null || item.getQty() <= 0) throw invalid("入库数量必须大于0");
            BigDecimal price = item.getPrice();
            if (price != null && (price.signum() < 0 || price.scale() > 2 || price.precision() - price.scale() > 10)) {
                throw invalid("入库单价必须是非负且不超过decimal(12,2)的数值");
            }
            if (item.getBatchNo() != null && item.getBatchNo().length() > 50) throw invalid("批次号不能超过50个字符");
            if (item.getBatchNo() == null) item.setBatchNo("");
            if (item.getProductionDate() != null && item.getExpireDate() != null
                    && item.getExpireDate().isBefore(item.getProductionDate()))
                throw invalid("失效日期不能早于生产日期");
            Long locationId = item.getLocationId();
            Location location = locationId == null || locationId <= 0 ? null : locationMapper.selectById(locationId);
            if (location == null) throw invalid("上架库位不存在");
            Area area = location.getAreaId() == null ? null : areaMapper.selectById(location.getAreaId());
            if (area == null || !warehouseId.equals(area.getWarehouseId())) throw invalid("上架库位不属于入库仓库");
            try {
                totalQty = Math.addExact(totalQty, item.getQty());
            } catch (ArithmeticException ex) {
                throw invalid("入库总数量超出整数范围");
            }
        }
        return totalQty;
    }

    private int updateStatus(Long stockInId, Integer status) {
        StockIn stockIn = new StockIn();
        stockIn.setStockInId(stockInId);
        stockIn.setStatus(status);
        return stockInMapper.updateById(stockIn);
    }

    private StockInException invalid(String message) {
        return new StockInException(BaseCode.INVALID_ARGUMENT, message);
    }
}
