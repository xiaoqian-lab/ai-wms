package org.example.dto;

import java.util.List;
import lombok.Data;

@Data
public class UserSaveDto {
  private String username;
  private String password;
  private Integer status;
  private List<Long> roleIds;
}
