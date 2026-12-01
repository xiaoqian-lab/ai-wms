package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.example.entity.StockMove;

public interface StockMoveMapper extends BaseMapper<StockMove> {

    /**
     * 分页查询移库单列表（联表带出仓库名称、商品编码名称与源/目标库位编码）
     *
     * @param page      分页对象
     * @param stockMove 查询条件
     * @return 分页结果
     */
    Page<StockMove> selectStockMoveList(@Param("page") Page<StockMove> page, @Param("stockMove") StockMove stockMove);

    /**
     * 根据移库单ID查询移库单（联表带出名称编码，详情与执行报错用）
     *
     * @param moveId 移库单Id
     * @return 移库单
     */
    StockMove selectStockMoveByMoveId(@Param("moveId") Long moveId);

    /**
     * 查询单号前缀下的最大单号（单号生成：YK+日期+4位流水）
     *
     * @param prefix 单号前缀
     * @return 当前最大单号，无则返回null
     */
    String selectStockMoveMaxNo(@Param("prefix") String prefix);
}
