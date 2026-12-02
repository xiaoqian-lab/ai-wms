package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/** 盘点单明细，保存账面快照和实盘差异。 */
@Data
@TableName("stock_check_item")
public class StockCheckItem {

    @TableId(value = "item_id", type = IdType.AUTO)
    private Long itemId;

    private Long checkId;
    private Long goodsId;
    private Long locationId;
    private String batchNo;
    private Integer bookQty;

    // 未实盘或未提交差异时可为 NULL。
    private Integer actualQty;
    private Integer diffQty;

    @TableField(exist = false)
    private String goodsCode;

    @TableField(exist = false)
    private String goodsName;

    @TableField(exist = false)
    private String spec;

    @TableField(exist = false)
    private String unit;

    @TableField(exist = false)
    private String locationCode;
}
