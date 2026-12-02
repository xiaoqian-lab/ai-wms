package org.example.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.entity.base.BaseTableData;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class Role extends BaseTableData {
  @TableId(type = IdType.AUTO)
  private Long roleId;

  private String roleName;
  private String roleCode;

  private Integer sortOrder;
  private String remark;

  private Integer status;
}
