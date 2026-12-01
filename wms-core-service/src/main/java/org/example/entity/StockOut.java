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

/** 出库单。 */
@Data
@TableName("stock_out")
public class StockOut {
    // 出库单主键。
    @TableId(value = "stock_out_id", type = IdType.AUTO)
    private Long stockOutId;
    // 出库单号，格式为 CK+yyyyMMdd+4位流水号。
    private String stockOutNo;
    // 出库类型：1销售出库、2采购退货出库、3调拨出库、4其他出库。
    private Integer outType;
    // 往来对象ID：销售对应客户，采购退货对应供应商；调拨和其他出库可为空。
    private Long bizId;
    // 出库仓库ID。
    private Long warehouseId;
    // 出库明细数量之和。
    private Integer totalQty;
    // 单据状态：0草稿、1待审核、2已审核、3已出库、4已取消。
    private Integer status;
    // 制单人。
    private String createBy;
    // 创建时间。
    private LocalDateTime createTime;
    // 出库单备注。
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

    // 往来对象名称，按出库类型对应供应商或客户，联表查询填充。
    @TableField(exist = false)
    private String bizName;

    // 出库单全部明细，详情查询填充，不属于 stock_out 表。
    @TableField(exist = false)
    private List<StockOutItem> items = new ArrayList<>();
}
