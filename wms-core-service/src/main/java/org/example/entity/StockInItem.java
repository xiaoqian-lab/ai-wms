package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 入库单明细。 */
@Data
@TableName("stock_in_item")
public class StockInItem {
    // 入库明细主键。
    @TableId(value = "item_id", type = IdType.AUTO)
    private Long itemId;
    // 所属入库单ID。
    private Long stockInId;
    // 入库商品ID。
    private Long goodsId;
    // 本条明细的入库数量。
    private Integer qty;
    // 入库单价，可为空。
    private BigDecimal price;
    // 商品批次号；无批次时为空字符串。
    private String batchNo;
    // 生产日期，可为空。
    private LocalDate productionDate;
    // 失效日期，可为空。
    private LocalDate expireDate;
    // 上架库位ID。
    private Long locationId;

    // 商品编码，联表查询填充，不属于 stock_in_item 表。
    @TableField(exist = false)
    private String goodsCode;

    // 商品名称，联表查询填充，不属于 stock_in_item 表。
    @TableField(exist = false)
    private String goodsName;

    // 商品规格型号，联表查询填充，不属于 stock_in_item 表。
    @TableField(exist = false)
    private String spec;

    // 商品基本单位，联表查询填充，不属于 stock_in_item 表。
    @TableField(exist = false)
    private String unit;

    // 上架库位编码，联表查询填充，不属于 stock_in_item 表。
    @TableField(exist = false)
    private String locationCode;
}
