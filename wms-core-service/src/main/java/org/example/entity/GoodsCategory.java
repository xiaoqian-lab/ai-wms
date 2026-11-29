package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.entity.base.BaseTableData;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品分类对象
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("goods_category")
@Schema(description = "商品分类")
public class GoodsCategory extends BaseTableData {

    @Schema(description = "分类ID")
    @TableId(value = "category_id", type = IdType.AUTO)
    private Long categoryId;

    @Schema(description = "父分类ID，0表示顶级分类")
    @TableField("parent_id")
    private Long parentId;

    @Schema(description = "分类名称")
    @TableField("category_name")
    private String categoryName;

    @Schema(description = "显示排序")
    @TableField("sort")
    private Integer sort;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;

    @Schema(description = "子分类列表")
    @TableField(exist = false)
    private List<GoodsCategory> children = new ArrayList<>();
}
