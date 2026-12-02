package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.entity.Inventory;
import org.example.vo.InventorySumVo;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface InventoryMapper extends BaseMapper<Inventory> {
    /** 按唯一库存维度原子新增或累加入库数量。 */
    int addStockInQty(@Param("warehouseId") Long warehouseId,
                      @Param("locationId") Long locationId,
                      @Param("goodsId") Long goodsId,
                      @Param("batchNo") String batchNo,
                      @Param("qty") Integer qty);

    /** 原子扣减库存；库存不足或冻结数量不可用时不更新。 */
    int subtractStockOutQty(@Param("warehouseId") Long warehouseId,
                            @Param("locationId") Long locationId,
                            @Param("goodsId") Long goodsId,
                            @Param("batchNo") String batchNo,
                            @Param("qty") Integer qty);

    /** 仅在可用库存充足时原子增加冻结数量。 */
    int addFrozenQty(@Param("warehouseId") Long warehouseId,
                     @Param("locationId") Long locationId,
                     @Param("goodsId") Long goodsId,
                     @Param("batchNo") String batchNo,
                     @Param("qty") Integer qty);

    /** 仅在冻结数量充足时原子扣减冻结数量。 */
    int subtractFrozenQty(@Param("warehouseId") Long warehouseId,
                          @Param("locationId") Long locationId,
                          @Param("goodsId") Long goodsId,
                          @Param("batchNo") String batchNo,
                          @Param("qty") Integer qty);

    /** 读取本事务刚更新的库存行，供流水记录变动前后数量。 */
    Inventory selectByKeyForUpdate(@Param("warehouseId") Long warehouseId,
                                   @Param("locationId") Long locationId,
                                   @Param("goodsId") Long goodsId,
                                   @Param("batchNo") String batchNo);

    List<Inventory> selectInventoryListByGoodsId(@Param("goodsId") Long goodsId);

    List<InventorySumVo> selectInventorySumByGoodsIds(@Param("goodsIds") Collection<Long> goodsIds);

    /**
     * 多条件分页查询库存列表
     * @param page 分页对象
     * @param inventory 查询条件
     * @return 分页结果
     */
    Page<Inventory> selectInventoryList(@Param("page") Page<Inventory> page, @Param("inventory") Inventory inventory);

}
