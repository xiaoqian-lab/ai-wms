package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 商品分类对象
 */
@Data
@TableName("goods_category")
@Schema(description = "商品分类")
public class GoodsCategory {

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

    // 插入时依赖数据库默认值自动填充，新增时无需手动赋值。
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private Date createTime;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;

    @Schema(description = "子分类列表")
    @TableField(exist = false)
    private List<GoodsCategory> children = new ArrayList<>();
}
