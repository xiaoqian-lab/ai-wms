package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.entity.base.BaseTableData;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("location")
public class Location extends BaseTableData {

    //库位ID(主键)
    @TableId(value = "location_id", type = IdType.AUTO)
    private Long locationId;

    //所属库区ID(关联area.area_id)
    @TableField("area_id")
    private Long areaId;

    //库位编码(同一库区内唯一)
    @TableField("location_code")
    private String locationCode;

    //库位类型(1存储 2拣货 3暂存 4不合格)
    @TableField("location_type")
    private Integer locationType;

    //备注
    @TableField("remark")
    private String remark;

    //所属库区ID的非持久化镜像(非数据库字段，联表查询填充；供编辑库位时回显"仓库>库区"级联下拉的第一级)
    @TableField(exist = false)
    private Long warehouseId;

    //所属库区名称(非数据库字段，列表展示"所属库区"时由联表查询填充)
    @TableField(exist = false)
    private String areaName;

    //所属仓库名称(非数据库字段，列表展示"所属仓库"时由联表查询填充)
    @TableField(exist = false)
    private String warehouseName;

}
