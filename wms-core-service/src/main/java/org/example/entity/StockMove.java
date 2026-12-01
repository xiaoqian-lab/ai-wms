package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/** 移库单：同一仓库内将一个商品批次从源库位移至目标库位。 */
@Data
@TableName("stock_move")
public class StockMove {

    @TableId(value = "move_id", type = IdType.AUTO)
    private Long moveId;

    private String moveNo;
    private Long warehouseId;
    private Long goodsId;
    private String batchNo;
    private Long fromLocationId;
    private Long toLocationId;
    private Integer qty;

    // 0待移库、1已完成、2已取消。
    private Integer status;

    private String createBy;
    private LocalDateTime createTime;
    private String remark;

    // 联表查询填充的展示字段。
    @TableField(exist = false)
    private String warehouseName;

    @TableField(exist = false)
    private String goodsCode;

    @TableField(exist = false)
    private String goodsName;

    @TableField(exist = false)
    private String fromLocationCode;

    @TableField(exist = false)
    private String toLocationCode;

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
