package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.StockOutItem;

import java.util.List;

public interface StockOutItemMapper extends BaseMapper<StockOutItem> {

    /**
     * 查询某张出库单的全部明细（联表查商品编码/名称/规格/单位与库位编码）
     * @param stockOutId 出库单Id
     * @return 明细列表
     */
    List<StockOutItem> selectItemByStockOutId(@Param("stockOutId") Long stockOutId);

    /**
     * 删除某张出库单的全部明细（修改出库单时先删后插）
     * @param stockOutId 出库单Id
     * @return 删除的行数
     */
    int deleteByStockOutIdInt(@Param("stockOutId") Long stockOutId);
}
