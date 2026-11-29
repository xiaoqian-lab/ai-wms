package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.entity.base.BaseTableData;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("warehouse")
public class Warehouse extends BaseTableData {

    //仓库ID(主键)
    @TableId(value = "warehouse_id", type = IdType.AUTO)
    private Long warehouseId;

    //仓库编码(全局唯一)
    @TableField("warehouse_code")
    private String warehouseCode;

    //仓库名称
    @TableField("warehouse_name")
    private String warehouseName;

    //仓库地址
    @TableField("address")
    private String address;

    //备注
    @TableField("remark")
    private String remark;

    //下属库区列表(非数据库字段，三级树形结构组装使用，查询时初始化为空列表避免前端判空)
    @TableField(exist = false)
    private List<Area> children = new ArrayList<Area>();

}
