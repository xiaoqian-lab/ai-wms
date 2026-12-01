package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 出库单明细。 */
@Data
@TableName("stock_out_item")
public class StockOutItem {
    // 出库明细主键。
    @TableId(value = "item_id", type = IdType.AUTO)
    private Long itemId;
    // 所属出库单ID。
    private Long stockOutId;
    // 出库商品ID。
    private Long goodsId;
    // 本条明细的出库数量。
    private Integer qty;
    // 出库单价，可为空。
    private BigDecimal price;
    // 商品批次号；无批次时为空字符串。
    private String batchNo;
    // 生产日期，可为空。
    private LocalDate productionDate;
    // 失效日期，可为空。
    private LocalDate expireDate;
    // 拣货库位ID。
    private Long locationId;

    // 商品编码，联表查询填充，不属于 stock_out_item 表。
    @TableField(exist = false)
    private String goodsCode;

    // 商品名称，联表查询填充，不属于 stock_out_item 表。
    @TableField(exist = false)
    private String goodsName;

    // 商品规格型号，联表查询填充，不属于 stock_out_item 表。
    @TableField(exist = false)
    private String spec;

    // 商品基本单位，联表查询填充，不属于 stock_out_item 表。
    @TableField(exist = false)
    private String unit;

    // 拣货库位编码，联表查询填充，不属于 stock_out_item 表。
    @TableField(exist = false)
    private String locationCode;
}
