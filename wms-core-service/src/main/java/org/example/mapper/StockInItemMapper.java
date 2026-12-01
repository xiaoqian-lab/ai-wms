package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.StockInItem;

import java.util.List;

public interface StockInItemMapper extends BaseMapper<StockInItem> {

    /**
     * 查询某张入库单的全部明细（联表查商品编码/名称/规格/单位与库位编码）
     * @param stockInId 入库单Id
     * @return 明细列表
     */
    List<StockInItem> selectItemByStockInId(@Param("stockInId") Long stockInId);

    /**
     * 删除某张入库单的全部明细（修改入库单时先删后插）
     * @param stockInId 入库单Id
     * @return 删除的行数
     */
    int deleteByStockInIdInt(@Param("stockInId") Long stockInId);
}
