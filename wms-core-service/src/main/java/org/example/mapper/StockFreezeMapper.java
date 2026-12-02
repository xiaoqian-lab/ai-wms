package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.example.entity.StockFreeze;

public interface StockFreezeMapper extends BaseMapper<StockFreeze> {

    /**
     * 分页查询冻结记录列表(联表带出仓库名称、库位编码、商品编码名称)
     * @param page 分页对象
     * @param stockFreeze 查询参数(单号/状态/仓库/商品关键词/时间段)
     * @return 分页结果
     */
    Page<StockFreeze> selectStockFreezeList(@Param("page") Page<StockFreeze> page, @Param("stockFreeze") StockFreeze stockFreeze);

    /**
     * 根据冻结单ID查询冻结记录(联表带出名称编码，详情与解冻报错文案用)
     * @param freezeId 冻结单ID
     * @return 冻结记录
     */
    StockFreeze selectStockFreezeByFreezeId(@Param("freezeId") Long freezeId);

    /** 锁定冻结记录，防止并发解冻超过剩余冻结量。 */
    StockFreeze selectStockFreezeByFreezeIdForUpdate(@Param("freezeId") Long freezeId);

    /**
     * 查询单号前缀下的最大单号(单号生成用: DJ+日期+4位流水，取当天最大流水+1)
     * @param prefix 单号前缀(如 DJ20261031)
     * @return 当前最大单号，没有则返回 null
     */
    String selectStockFreezeMaxNo(@Param("prefix") String prefix);
}
