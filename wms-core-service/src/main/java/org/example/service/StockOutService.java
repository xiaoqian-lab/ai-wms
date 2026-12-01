package org.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.entity.StockOut;

public interface StockOutService {

    /**
     * 分页查询出库单列表
     * @param page 分页对象
     * @param stockOut 查询参数（单号/类型/状态/仓库/时间段）
     * @return 分页结果
     */
    Page<StockOut> selectStockOutList(Page<StockOut> page, StockOut stockOut);

    /**
     * 根据出库单ID查询出库单详情（主单+全部明细）
     * @param stockOutId 出库单ID
     * @return 出库单
     */
    StockOut selectStockOutByStockOutId(Long stockOutId);

    /**
     * 新增出库单（草稿）
     * @param stockOut 主单 + 明细列表
     * @return 是否新增成功
     */
    int insertStockOut(StockOut stockOut);

    /**
     * 修改出库单
     * @param stockOut 主单+ 明细列表
     * @return 是否修改成功
     */
    int updateStockOut(StockOut stockOut);

    /**
     * 删除出库单（仅草稿状态可删）
     * @param stockOutIds 出库单Id数组
     * @return 删除的行数
     */
    int deleteStockOutByStockOutIds(Long[] stockOutIds);

    /**
     * 提交审核 （草稿0--待审核1）
     * @param stockOutId 出库单Id
     * @return 是否提交成功
     */
    int submitStockOut(Long stockOutId);

    /**
     * 审核通过（待审核1---已审核2）
     * @param stockOutId 出库单Id
     * @return 是否审核成功
     */
    int auditStockOut(Long stockOutId);

    /**
     * 驳回（待审核1 -- 草稿0）
     * @param stockOutId 出库单Id
     * @return 是否驳回成功
     */
    int rejectStockOut(Long stockOutId);

    /**
     * 取消（草稿/待审核 -- 取消4）
     * @param stockOutId 出库单Id
     * @return 是否取消成功
     */
    int cancelStockOut(Long stockOutId);

    /**
     * 执行出库（已审核2 -- 已出库3）
     * @param stockOutId 出库单ID
     * @return 是否执行成功
     */
    int executeStockOut(Long stockOutId);

}
