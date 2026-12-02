package org.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.entity.StockCheck;

public interface StockCheckService {

    /**
     * 分页查询盘点单列表
     * @param page 分页对象
     * @param stockCheck 查询参数(单号/状态/仓库/时间段)
     * @return 分页结果
     */
    Page<StockCheck> selectStockCheckList(Page<StockCheck> page, StockCheck stockCheck);

    /**
     * 根据盘点单ID查询盘点单详情(主单联表带出名称 + 全部明细)
     * @param checkId 盘点单ID
     * @return 盘点单
     */
    StockCheck selectStockCheckByCheckId(Long checkId);

    /**
     * 新增盘点单(按范围对当前库存 qty>0 做快照，状态置为待盘点)
     * @param stockCheck 盘点单
     * @return 是否新增成功
     */
    int insertStockCheck(StockCheck stockCheck);

    /**
     * 开始盘点(待盘点 0 -> 盘点中 1)
     * @param checkId 盘点单ID
     * @return 是否开始成功
     */
    int startCheck(Long checkId);

    /**
     * 保存实盘录入(盘点中可多次调用，只更新明细 actual_qty)
     * @param stockCheck 盘点单(携带 checkId 与 itemList)
     * @return 保存的明细行数
     */
    int saveCheckItems(StockCheck stockCheck);

    /**
     * 提交盘点(盘点中 1 -> 待审核 2)：校验全部明细已录入，逐条固化差异 diff = 实盘 - 账面
     * @param checkId 盘点单ID
     * @return 是否提交成功
     */
    int submitCheck(Long checkId);

    /**
     * 审核通过(待审核 2 -> 已完成 3)：差异自动调账(盘盈加/盘亏减)、回事务写库存流水(业务类型=盘点)
     * @param checkId 盘点单ID
     * @return 是否审核成功
     */
    int auditCheck(Long checkId);

    /**
     * 驳回(待审核 2 -> 盘点中 1)，退回修正实盘数量后重新提交
     * @param checkId 盘点单ID
     * @return 是否驳回成功
     */
    int rejectCheck(Long checkId);

    /**
     * 取消(待盘点 0 / 盘点中 1 / 待审核 2 -> 已取消 4)
     * @param checkId 盘点单ID
     * @return 是否取消成功
     */
    int cancelCheck(Long checkId);

    /**
     * 删除盘点单(仅待盘点 0 状态，主子表同删)
     * @param checkIds 盘点单ID数组
     * @return 删除的行数
     */
    int deleteStockCheckByCheckIds(Long[] checkIds);
}
