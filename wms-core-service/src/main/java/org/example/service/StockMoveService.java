package org.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.entity.StockMove;

/** 移库单服务。 */
public interface StockMoveService {
    /** 多条件分页查询移库单。 */
    Page<StockMove> selectStockMoveList(Page<StockMove> page, StockMove stockMove);

    /** 按 ID 查询移库单详情，不存在时返回业务 404。 */
    StockMove selectStockMoveByMoveId(Long moveId);

    /** 新增待移库单。 */
    int insertStockMove(StockMove stockMove);

    /** 修改待移库单。 */
    int updateStockMove(StockMove stockMove);

    /** 批量删除待移库单。 */
    int deleteStockMoveByMoveIds(Long[] moveIds);

    /** 取消待移库单。 */
    int cancelStockMove(Long moveId);

    /** 执行移库并记录源、目标库位库存流水。 */
    int executeStockMove(Long moveId);
}
