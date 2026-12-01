package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/** 库存调整单：一张单据调整一个仓库、库位、商品及批次的库存。 */
@Data
@TableName("stock_adjust")
public class StockAdjust {

    @TableId(value = "adjust_id", type = IdType.AUTO)
    private Long adjustId;

    // 调整单号：TZ+yyyyMMdd+4位流水。
    private String adjustNo;

    // 调整类型：1报损、2报溢、3赠品、4盘盈、5盘亏、6其他。
    private Integer adjustType;

    private Long warehouseId;
    private Long locationId;
    private Long goodsId;
    private String batchNo;

    // 带符号的调整数量：报损、盘亏为负；报溢、赠品、盘盈为正。
    private Integer qty;

    private String reason;

    // 0草稿、1待审核、2已审核、3已执行、4已取消。
    private Integer status;

    private String createBy;
    private LocalDateTime createTime;
    private String remark;

    @TableField(exist = false)
    private String warehouseName;

    @TableField(exist = false)
    private String locationCode;

    @TableField(exist = false)
    private String goodsCode;

    @TableField(exist = false)
    private String goodsName;

    @JsonIgnore
    @TableField(exist = false)
    private String goodsKeyword;

    @JsonIgnore
    @TableField(exist = false)
    private String beginTime;

    @JsonIgnore
    @TableField(exist = false)
    private String endTime;
}
