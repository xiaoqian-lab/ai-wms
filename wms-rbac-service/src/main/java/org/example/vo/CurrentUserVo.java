package org.example.vo;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.entity.Menu;

@Data
@AllArgsConstructor
public class CurrentUserVo {
  private Long userId;
  private String username;
  private boolean admin;
  private List<Menu> menus;
}
