package org.example.config;

import java.util.HashSet;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** 兼容已有菜单表，仅新增展示字段并整理系统菜单目录。 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class MenuSchemaMigration implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    @Override
    public void run(ApplicationArguments args) {
        var columns = jdbc.query("SELECT * FROM sys_menu WHERE 1=0", rs -> {
            var names = new HashSet<String>();
            var metadata = rs.getMetaData();
            for (int i = 1; i <= metadata.getColumnCount(); i++) {
                names.add(metadata.getColumnName(i).toLowerCase(Locale.ROOT));
            }
            return names;
        });
        if (!columns.contains("menu_type")) jdbc.execute("ALTER TABLE sys_menu ADD COLUMN menu_type VARCHAR(1) NOT NULL DEFAULT 'M'");
        if (!columns.contains("icon")) jdbc.execute("ALTER TABLE sys_menu ADD COLUMN icon VARCHAR(64) NOT NULL DEFAULT ''");
        if (!columns.contains("component")) jdbc.execute("ALTER TABLE sys_menu ADD COLUMN component VARCHAR(200) NOT NULL DEFAULT ''");
        boolean upgraded = !columns.contains("menu_type") || !columns.contains("icon") || !columns.contains("component");
        if (!upgraded && jdbc.queryForObject("SELECT COUNT(*) FROM sys_menu WHERE path='/system'", Integer.class) > 0) {
            fillBuiltInDefaults();
            return;
        }
        for (Long parentId : jdbc.queryForList("SELECT DISTINCT parent_id FROM sys_menu WHERE parent_id<>0", Long.class)) {
            jdbc.update("UPDATE sys_menu SET menu_type='D' WHERE menu_id=?", parentId);
        }
        jdbc.update("INSERT INTO sys_menu(menu_name,path,permission,sort_order,menu_type,icon) SELECT '系统管理','/system','',99,'D','Setting' WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='/system')");
        jdbc.update("UPDATE sys_menu SET menu_type='D' WHERE path IN ('/base-data','/system')");
        jdbc.update("UPDATE sys_menu SET parent_id=(SELECT menu_id FROM (SELECT DISTINCT menu_id FROM sys_menu WHERE path='/system') directory) WHERE path IN ('/users','/roles','/menus') AND parent_id=0");
        // 已有角色拥有系统子菜单时，同步补齐目录授权，避免升级后导航丢失。
        jdbc.update("INSERT INTO sys_role_menu(role_id,menu_id) SELECT DISTINCT rm.role_id,parent.menu_id FROM sys_role_menu rm JOIN sys_menu child ON child.menu_id=rm.menu_id JOIN sys_menu parent ON parent.menu_id=child.parent_id WHERE parent.path='/system' AND NOT EXISTS(SELECT 1 FROM sys_role_menu granted WHERE granted.role_id=rm.role_id AND granted.menu_id=parent.menu_id)");
        fillBuiltInDefaults();
    }

    private void fillBuiltInDefaults() {
        String[][] defaults = {{"/index","HomeFilled","system/index"},{"/system","Setting",""},{"/base-data","Collection",""},{"/suppliers","OfficeBuilding","wms/supplier/index"},{"/customers","User","wms/customer/index"},{"/users","User","system/user/index"},{"/roles","UserFilled","system/role/index"},{"/menus","Grid","system/menu/index"}};
        for (var item : defaults) {
            jdbc.update("UPDATE sys_menu SET icon=? WHERE path=? AND (icon IS NULL OR TRIM(icon)='')", item[1], item[0]);
            jdbc.update("UPDATE sys_menu SET component=? WHERE path=? AND (component IS NULL OR TRIM(component)='')", item[2], item[0]);
        }
    }
}
