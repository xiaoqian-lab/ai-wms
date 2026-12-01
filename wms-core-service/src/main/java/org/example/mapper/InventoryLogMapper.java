package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.example.entity.InventoryLog;

public interface InventoryLogMapper extends BaseMapper<InventoryLog> {

    /**
     * 分页查询某商品的库存流水
     * @param page 分页对象
     * @param goodsId 商品Id
     * @return 分页结果
     */
    Page<InventoryLog> selectLogListByGoodsId(@Param("page") Page<InventoryLog> page, @Param("goodsId") Long goodsId);

    /**
     * 多条件分页查询库存流水
     * @param page 分页对象
     * @param inventoryLog 查询条件
     * @return 查询结果
     */
    Page<InventoryLog> selectLogList(@Param("page") Page<InventoryLog> page,@Param("inventoryLog") InventoryLog inventoryLog);
}
