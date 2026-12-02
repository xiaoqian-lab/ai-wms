package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.StockCheckItem;

import java.util.List;

public interface StockCheckItemMapper extends BaseMapper<StockCheckItem> {

    /**
     * 查询盘点单的全部明细(联表带出商品编码名称与库位编码，按库位/商品排序方便现场逐位盘点)
     * @param checkId 盘点单ID
     * @return 明细列表
     */
    List<StockCheckItem> selectItemsByCheckId(@Param("checkId") Long checkId);

    /**
     * 按盘点单ID删除其全部明细(删除盘点单时主子表同删用)
     * @param checkId 盘点单ID
     * @return 删除的行数
     */
    int deleteByCheckId(@Param("checkId") Long checkId);

}
