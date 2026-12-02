package org.example.config;

import java.util.HashSet;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** 为已有角色表补齐顺序与备注字段。 */
@Component
@RequiredArgsConstructor
public class RoleSchemaMigration implements ApplicationRunner {
  private final JdbcTemplate jdbc;

  @Override
  public void run(ApplicationArguments args) {
    var columns = jdbc.query("SELECT * FROM sys_role WHERE 1=0", rs -> {
      var names = new HashSet<String>();
      var metadata = rs.getMetaData();
      for (int i = 1; i <= metadata.getColumnCount(); i++)
        names.add(metadata.getColumnName(i).toLowerCase(Locale.ROOT));
      return names;
    });
    if (!columns.contains("sort_order"))
      jdbc.execute("ALTER TABLE sys_role ADD COLUMN sort_order INT NOT NULL DEFAULT 0 COMMENT '角色顺序'");
    if (!columns.contains("remark"))
      jdbc.execute("ALTER TABLE sys_role ADD COLUMN remark VARCHAR(500) DEFAULT NULL COMMENT '备注'");
  }
}
