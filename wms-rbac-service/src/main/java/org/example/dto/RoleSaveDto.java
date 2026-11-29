package org.example.dto;

import java.util.List;
import lombok.Data;

@Data
public class RoleSaveDto {
  private String roleName;
  private String roleCode;
  private Integer status;
  private List<Long> menuIds;
}
