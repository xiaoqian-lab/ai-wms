package org.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.entity.Inventory;
import org.example.entity.InventoryLog;
import org.example.entity.StockWarning;
import org.example.vo.InventorySumVo;

import java.util.Collection;
import java.util.List;

/**
 * 实时库存服务接口，供商品管理查询库存和流水。
 */
public interface InventoryService {

    /**
     * 查询商品在各仓库、库位及批次的库存分布明细。
     * @param goodsId 商品ID
     * @return 库存分布列表
     */
    List<Inventory> selectInventoryListByGoodsId(Long goodsId);

    /** 按商品汇总在库数量及可用数量，空 ID 集合返回空列表。 */
    List<InventorySumVo> selectInventorySumByGoodsIds(Collection<Long> goodsIds);

    /**
     * 分页查询某商品的库存流水
     * @param page 分页对象
     * @param goodsId 商品ID
     * @return 分页结果
     */
    Page<InventoryLog> selectLogListByGoodsId(Page<InventoryLog> page, Long goodsId);

    /**
     * 多条件分页查询实时库存。
     * @param page 分页对象
     * @param inventory 查询条件（仓库、库区、库位、商品关键词、批次等）
     * @return 分页结果
     */
    Page<Inventory> selectInventoryList(Page<Inventory> page, Inventory inventory);

    /**
     * 多条件分页查询库存流水。
     * @param page 分页对象
     * @param inventoryLog 查询条件（业务类型、单号、商品关键词、仓库、库位、时间段）
     * @return 分页结果
     */
    Page<InventoryLog> selectLogList(Page<InventoryLog> page, InventoryLog inventoryLog);

    /** 按预警类型和商品关键词分页查询启用商品的库存预警。 */
    Page<StockWarning> selectStockWarning(Page<StockWarning> page, StockWarning query);
}
