package org.example.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.entity.base.BaseTableData;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class Menu extends BaseTableData {
  @TableId(type = IdType.AUTO)
  private Long menuId;

  private Long parentId;
  private String menuName;
  private String path;
  private String permission;
  private Integer sortOrder;
  // D：目录，M：菜单
  private String menuType;
  private String icon;
  private String component;

  private Integer status;
}
