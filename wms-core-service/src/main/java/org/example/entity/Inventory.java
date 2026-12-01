package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.entity.base.BaseTableData;

/** 实时库存。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inventory")
public class Inventory extends BaseTableData {
    // 实时库存主键。
    @TableId(value = "inventory_id", type = IdType.AUTO)
    private Long inventoryId;
    // 库存所在仓库ID。
    private Long warehouseId;
    // 库存所在库位ID。
    private Long locationId;
    // 库存对应商品ID。
    private Long goodsId;
    // 商品批次号；无批次时为空字符串。
    private String batchNo;
    // 在库数量。
    private Integer qty;
    // 冻结数量；可用数量 = qty - frozenQty。
    private Integer frozenQty;

    // 仓库名称，查询展示字段，不属于 inventory 表。
    @TableField(exist = false)
    private String warehouseName;

    // 库位编码，查询展示字段，不属于 inventory 表。
    @TableField(exist = false)
    private String locationCode;

    // 当前商品在全部库位的在库数量汇总，查询时填充。
    @TableField(exist = false)
    private Integer totalQty;

    // 当前库存记录的可用数量，即 qty - frozenQty，查询时计算。
    @TableField(exist = false)
    private Integer availableQty;
}
