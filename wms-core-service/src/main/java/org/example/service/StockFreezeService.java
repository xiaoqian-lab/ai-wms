package org.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.entity.StockFreeze;

/** 库存冻结及解冻服务。 */
public interface StockFreezeService {
    /** 多条件分页查询冻结记录。 */
    Page<StockFreeze> selectStockFreezeList(Page<StockFreeze> page, StockFreeze stockFreeze);

    /** 查询冻结记录详情。 */
    StockFreeze selectStockFreezeByFreezeId(Long freezeId);

    /** 冻结可用库存并创建记录。 */
    int insertStockFreeze(StockFreeze stockFreeze);

    /** 按 thisUnfreezeQty 部分或全部解冻。 */
    int unfreezeStockFreeze(StockFreeze stockFreeze);
}
