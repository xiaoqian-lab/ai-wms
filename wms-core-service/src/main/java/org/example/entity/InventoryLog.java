package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 库存流水。 */
@Data
@TableName("inventory_log")
public class InventoryLog {
    // 库存流水主键。
    @TableId(value = "log_id", type = IdType.AUTO)
    private Long logId;
    // 业务类型：1入库、2出库、3调整、4移库、5盘点。
    private Integer bizType;
    // 触发本次库存变动的业务单号。
    private String bizNo;
    // 发生变动的仓库ID。
    private Long warehouseId;
    // 发生变动的库位ID。
    private Long locationId;
    // 发生变动的商品ID。
    private Long goodsId;
    // 发生变动的商品批次号。
    private String batchNo;
    // 变动前在库数量。
    private Integer beforeQty;
    // 变动数量：入库为正，出库为负。
    private Integer changeQty;
    // 变动后在库数量。
    private Integer afterQty;
    // 操作时间。
    private LocalDateTime createTime;

    // 仓库名称，联表查询展示字段，不属于 inventory_log 表。
    @TableField(exist = false)
    private String warehouseName;

    // 库位编码，联表查询展示字段，不属于 inventory_log 表。
    @TableField(exist = false)
    private String locationCode;

    // 商品编码
    @TableField(exist = false)
    private String goodsCode;

    // 商品名称
    @TableField(exist = false)
    private String goodsName;

    // 规格型号
    @TableField(exist = false)
    private String spec;

    // 基本单位
    @TableField(exist = false)
    private String unit;

    // 商品关键词
    @TableField(exist = false)
    private String goodsKeyword;

    // 操作时间范围-起
    @TableField(exist = false)
    private String beginTime;

    // 操作时间范围-止
    @TableField(exist = false)
    private String endTime;
}
