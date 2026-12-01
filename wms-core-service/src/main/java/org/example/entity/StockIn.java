package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.LocalDate;

/** 入库单。 */
@Data
@TableName("stock_in")
public class StockIn {
    // 入库单主键。
    @TableId(value = "stock_in_id", type = IdType.AUTO)
    private Long stockInId;
    // 入库单号，格式为 RK+yyyyMMdd+4位流水号。
    private String stockInNo;
    // 入库类型：1采购入库、2销售退货入库、3调拨入库、4其他入库。
    private Integer inType;
    // 往来对象ID：采购对应供应商，退货对应客户；调拨和其他入库可为空。
    private Long bizId;
    // 入库仓库ID。
    private Long warehouseId;
    // 入库明细数量之和。
    private Integer totalQty;
    // 单据状态：0草稿、1待审核、2已审核、3已入库、4已取消。
    private Integer status;
    // 制单人。
    private String createBy;
    // 创建时间。
    private LocalDateTime createTime;
    // 入库单备注。
    private String remark;

    // 列表创建日期筛选条件，不映射数据库，也不对外返回。
    @JsonIgnore
    @TableField(exist = false)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate createTimeStart;

    @JsonIgnore
    @TableField(exist = false)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate createTimeEnd;

    // 仓库名称，联表查询填充
    @TableField(exist = false)
    private String warehouseName;

    // 往来对象名称，按入库类型对应供应商或客户，联表查询填充。
    @TableField(exist = false)
    private String bizName;

    // 入库单全部明细，详情查询填充，不属于 stock_in 表。
    @TableField(exist = false)
    private List<StockInItem> items = new ArrayList<>();
}
