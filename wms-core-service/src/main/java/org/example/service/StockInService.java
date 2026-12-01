package org.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.entity.StockIn;

/**
 * 入库单业务接口。
 */
public interface StockInService {

    /**
     * 分页查询入库单
     *
     * @param page    分页对象
     * @param stockIn 查询参数（支持单号、类型、往来对象、状态及仓库筛选）
     * @return 分页结果
     */
    Page<StockIn> selectStockInList(Page<StockIn> page, StockIn stockIn);

    /**
     * 根据入库单 ID 查询主单及全部明细。
     * @param stockInId 入库单ID
     * @return 入库单主单及明细
     */
    StockIn selectStockInByStockInId(Long stockInId);

    /**
     * 新增草稿入库单及明细。
     * @param stockIn 入库单及明细数据
     * @return 受影响行数
     */
    int insertStockIn(StockIn stockIn);

    /**
     * 修改草稿入库单及明细。
     * @param stockIn 入库单及明细数据
     * @return 受影响行数
     */
    int updateStockIn(StockIn stockIn);

    /**
     * 批量删除草稿入库单及其明细。
     * @param stockInIds 入库单ID数组
     * @return 删除的入库单数量
     */
    int deleteStockInByStockInIds(Long[] stockInIds);

    /**
     * 提交审核：草稿(0) → 待审核(1)。
     * @param stockInId 入库单ID
     * @return 受影响行数
     */
    int submitStockIn(Long stockInId);

    /**
     * 审核通过：待审核(1) → 已审核(2)。
     * @param stockInId 入库单ID
     * @return 受影响行数
     */
    int approveStockIn(Long stockInId);

    /**
     * 驳回：待审核(1) → 草稿(0)。
     * @param stockInId 入库单ID
     * @return 受影响行数
     */
    int rejectStockIn(Long stockInId);

    /**
     * 取消：草稿或待审核 → 已取消(4)。
     * @param stockInId 入库单ID
     * @return 受影响行数
     */
    int cancelStockIn(Long stockInId);

    /**
     * 执行入库：已审核(2) → 已入库(3)，同步增加库存并记录流水。
     * @param stockInId 入库单ID
     * @return 受影响行数
     */
    int executeStockIn(Long stockInId);
}
