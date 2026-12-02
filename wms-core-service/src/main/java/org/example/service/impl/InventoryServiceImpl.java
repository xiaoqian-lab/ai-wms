package org.example.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.example.entity.Inventory;
import org.example.entity.InventoryLog;
import org.example.entity.StockWarning;
import org.example.enums.BaseCode;
import org.example.exception.BusinessException;
import org.example.mapper.InventoryLogMapper;
import org.example.mapper.InventoryMapper;
import org.example.mapper.StockWarningMapper;
import org.example.service.InventoryService;
import org.example.vo.InventorySumVo;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {
    private final InventoryMapper inventoryMapper;
    private final InventoryLogMapper inventoryLogMapper;
    private final StockWarningMapper stockWarningMapper;

    /**
     * 查询商品在各仓库、库位及批次的库存分布明细。
     * @param goodsId 商品ID
     * @return 库存分布列表
     */
    @Override
    public List<Inventory> selectInventoryListByGoodsId(Long goodsId) {
        validateGoodsId(goodsId);
        List<Inventory> records = inventoryMapper.selectInventoryListByGoodsId(goodsId);
        if (records.isEmpty()) return records;
        List<InventorySumVo> sums = selectInventorySumByGoodsIds(List.of(goodsId));
        int totalQty = sums.isEmpty() ? 0 : Math.toIntExact(sums.getFirst().getTotalQty());
        for (Inventory record : records) {
            record.setTotalQty(totalQty);
            record.setAvailableQty(record.getQty() - record.getFrozenQty());
        }
        return records;
    }

    @Override
    public List<InventorySumVo> selectInventorySumByGoodsIds(Collection<Long> goodsIds) {
        if (goodsIds == null || goodsIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new BusinessException(BaseCode.INVALID_ARGUMENT, "商品ID无效");
        }
        if (goodsIds.isEmpty()) return List.of();
        return inventoryMapper.selectInventorySumByGoodsIds(goodsIds);
    }

    /**
     * 分页查询某商品的库存流水
     * @param page 分页对象
     * @param goodsId 商品ID
     * @return 分页结果
     */
    @Override
    public Page<InventoryLog> selectLogListByGoodsId(Page<InventoryLog> page, Long goodsId) {
        validateGoodsId(goodsId);
        validatePage(page);
        return inventoryLogMapper.selectLogListByGoodsId(page, goodsId);
    }

    @Override
    public Page<Inventory> selectInventoryList(Page<Inventory> page, Inventory inventory) {
        validatePage(page);
        return inventoryMapper.selectInventoryList(page, inventory);
    }

    @Override
    public Page<InventoryLog> selectLogList(Page<InventoryLog> page, InventoryLog inventoryLog) {
        validatePage(page);
        return inventoryLogMapper.selectLogList(page, inventoryLog);
    }

    @Override
    public Page<StockWarning> selectStockWarning(Page<StockWarning> page, StockWarning query) {
        validatePage(page);
        if (query != null && query.getWarningType() != null
                && query.getWarningType() != 0 && query.getWarningType() != 1 && query.getWarningType() != 2) {
            throw new BusinessException(BaseCode.INVALID_ARGUMENT, "预警类型无效");
        }
        return stockWarningMapper.selectStockWarning(page, query);
    }

    private void validatePage(Page<?> page) {
        if (page == null || page.getCurrent() < 1 || page.getSize() < 1 || page.getSize() > 100) {
            throw new BusinessException(BaseCode.INVALID_ARGUMENT, "分页参数无效，pageSize必须为1到100");
        }
    }

    private void validateGoodsId(Long goodsId) {
        if (goodsId == null || goodsId <= 0) {
            throw new BusinessException(BaseCode.INVALID_ARGUMENT, "商品ID无效");
        }
    }
}
