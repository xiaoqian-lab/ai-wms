package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 库存冻结记录：按仓库、库位、商品和批次记录冻结与解冻数量。 */
@Data
@TableName("stock_freeze")
public class StockFreeze {

    @TableId(value = "freeze_id", type = IdType.AUTO)
    private Long freezeId;

    private String freezeNo;
    private Long warehouseId;
    private Long locationId;
    private Long goodsId;
    private String batchNo;

    // 冻结数量为正数；累计解冻数量介于0和冻结数量之间。
    private Integer qty;
    private Integer unfreezeQty;

    // 1质量存疑、2客诉、3待报废、4其他。
    private Integer freezeType;
    private String reason;

    // 0冻结中、1已解冻。
    private Integer status;
    private String unfreezeBy;
    private LocalDateTime unfreezeTime;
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

    @TableField(exist = false)
    private Integer thisUnfreezeQty;

    @TableField(exist = false)
    private String goodsKeyword;

    @TableField(exist = false)
    private String beginTime;

    @TableField(exist = false)
    private String endTime;

}
