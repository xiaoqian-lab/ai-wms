package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 盘点单，按指定范围生成库存快照。 */
@Data
@TableName("stock_check")
public class StockCheck {

    @TableId(value = "check_id", type = IdType.AUTO)
    private Long checkId;

    private String checkNo;

    // 1全仓、2按库区、3按商品分类、4按指定商品。
    private Integer scope;

    private Long warehouseId;
    private Long areaId;
    private Long categoryId;

    // scope=4 时使用逗号分隔的商品ID列表。
    private String goodsIds;

    private Integer totalItems;

    // 0待盘点、1盘点中、2待审核、3已完成、4已取消。
    private Integer status;

    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    private String remark;

    @TableField(exist = false)
    private List<StockCheckItem> itemList;

    @TableField(exist = false)
    private String warehouseName;

    @TableField(exist = false)
    private String areaName;

    @TableField(exist = false)
    private String categoryName;

    @TableField(exist = false)
    private String beginTime;

    @TableField(exist = false)
    private String endTime;
}
