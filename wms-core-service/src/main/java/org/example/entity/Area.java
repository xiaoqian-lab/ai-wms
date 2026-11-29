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
@TableName("area")
public class Area extends BaseTableData {

    //库区ID(主键)
    @TableId(value = "area_id", type = IdType.AUTO)
    private Long areaId;

    //所属仓库ID(关联warehouse.warehouse_id)
    @TableField("warehouse_id")
    private Long warehouseId;

    //库区编码(同一仓库内唯一)
    @TableField("area_code")
    private String areaCode;

    //库区名称
    @TableField("area_name")
    private String areaName;

    //库区类型(1存储区 2拣货区 3暂存区 4不合格品区 5退货区)
    @TableField("area_type")
    private Integer areaType;

    //备注
    @TableField("remark")
    private String remark;

    //下属库位列表(非数据库字段，三级树形结构组装使用，查询时初始化为空列表避免前端判空)
    @TableField(exist = false)
    private List<Location> children = new ArrayList<Location>();

    //所属仓库名称(非数据库字段，列表展示"所属仓库"时由联表查询填充)
    @TableField(exist = false)
    private String warehouseName;

}
