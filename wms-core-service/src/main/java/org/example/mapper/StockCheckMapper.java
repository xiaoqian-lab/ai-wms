package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.example.entity.StockCheck;

public interface StockCheckMapper extends BaseMapper<StockCheck> {
    StockCheck selectByIdForUpdate(@Param("checkId") Long checkId);

    Long lockWarehouse(@Param("warehouseId") Long warehouseId);
    /**
     * 分页查询盘点单列表(联表带出仓库/库区/分类名称)
     * @param page 分页对象
     * @param stockCheck 查询参数(单号/状态/仓库/时间段)
     * @return 分页结果
     */
    Page<StockCheck> selectStockCheckList(@Param("page") Page<StockCheck> page, @Param("stockCheck") StockCheck stockCheck);

    /**
     * 根据盘点单ID查询盘点单(联表带出名称，详情接口用)
     * @param checkId 盘点单ID
     * @return 盘点单
     */
    StockCheck selectStockCheckByCheckId(@Param("checkId") Long checkId);

    /**
     * 查询单号前缀下的最大单号(单号生成用: PD+日期+4位流水，取当天最大流水+1)
     * @param prefix 单号前缀(如 PD20261031)
     * @return 当前最大单号，没有则返回 null
     */
    String selectStockCheckMaxNo(@Param("prefix") String prefix);

    /**
     * 统计仓库下未完成的盘点单数量(状态 0/1/2，创建时互斥校验用: 同仓库同时只允许一张未完成盘点单)
     * @param warehouseId 仓库ID
     * @return 未完成盘点单数量
     */
    int selectUnfinishedCount(@Param("warehouseId") Long warehouseId);
}
