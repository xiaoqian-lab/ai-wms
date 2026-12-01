package org.example.entity;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.entity.base.BaseTableData;

import java.util.List;

/**
 * 商品对象
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("goods")
@Schema(description = "商品")
public class Goods extends BaseTableData {

    @Schema(description = "商品ID")
    @TableId(value = "goods_id", type = IdType.AUTO)
    private Long goodsId;

    @Schema(description = "商品编码")
    @TableField("goods_code")
    private String goodsCode;

    @Schema(description = "商品名称")
    @TableField("goods_name")
    private String goodsName;

    @Schema(description = "商品分类ID")
    @TableField("category_id")
    private Long categoryId;

    @Schema(description = "规格型号")
    @TableField("spec")
    private String spec;

    @Schema(description = "基本单位(个/条/盒)")
    @TableField("unit")
    private String unit;

    @Schema(description = "安全库存下限，用于低库存预警")
    @TableField("min_stock")
    private Integer minStock;

    @Schema(description = "库存上限，null表示不设上限")
    @TableField("max_stock")
    private Integer maxStock;

    @Schema(description = "状态 0停用 1启用")
    @TableField("status")
    private Integer status;

    @Schema(description = "创建人")
    @TableField("create_by")
    private String createBy;

    @Schema(description = "更新人")
    @TableField("update_by")
    private String updateBy;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;

    // 查询辅助字段：包含当前分类及其子分类的ID，不入库、不对外返回。
    @JsonIgnore
    @Schema(hidden = true)
    @TableField(exist = false)
    private List<Long> categoryIds;

    // 当前库存汇总，由业务查询填充。
    @ExcelIgnore
    @TableField(exist = false)
    private Integer totalQty;

    // 可用库存 = 在库 - 冻结，由业务查询填充。
    @ExcelIgnore
    @TableField(exist = false)
    private Integer availableQty;
}
