package org.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.entity.StockAdjust;

/**
 * 库存调整单服务
 */
public interface StockAdjustService {

    /**
     * 分页查询调整单列表
     * @param page 分页对象
     * @param stockAdjust 查询参数
     * @return 分页结果
     */
    Page<StockAdjust> selectStockAdjustList(Page<StockAdjust> page, StockAdjust stockAdjust);

    /**
     * 根据调整单ID查询调整单详情
     * @param adjustId 调整单ID
     * @return 调整单
     */
    StockAdjust selectStockAdjustByAdjustId(Long adjustId);

    /**
     * 新增调整单
     * @param stockAdjust 调整单
     * @return 是否新增成功
     */
    int insertStockAdjust(StockAdjust stockAdjust);

    /**
     * 修改调整单(仅草稿状态可改)
     * @param stockAdjust 调整单
     * @return 是否修改成功
     */
    int updateStockAdjust(StockAdjust stockAdjust);

    /**
     * 删除调整单(仅草稿状态可删)
     * @param adjustIds 调整单ID数组
     * @return 删除的行数
     */
    int deleteStockAdjustByAdjustIds(Long[] adjustIds);

    /**
     * 提交审核
     */
    int submitStockAdjust(Long adjustId);

    /**
     * 审核通过
     */
    int auditStockAdjust(Long adjustId);


    /**
     * 驳回
     */
    int rejectStockAdjust(Long adjustId);

    /**
     * 取消
     */
    int cancelStockAdjust(Long adjustId);

    /**
     * 执行调整
     */
    int executeStockAdjust(Long adjustId);

}
