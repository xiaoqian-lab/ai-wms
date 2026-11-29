package org.example.config;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import static org.assertj.core.api.Assertions.assertThat;

class MenuSchemaMigrationTest {
    @Test
    void upgradesOldSchemaPreservesGrantsAndDoesNotOverwriteLaterEdits() {
        var jdbc = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:menu-upgrade;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", ""));
        jdbc.execute("CREATE TABLE sys_menu(menu_id BIGINT AUTO_INCREMENT PRIMARY KEY,parent_id BIGINT DEFAULT 0,menu_name VARCHAR(64),path VARCHAR(200) UNIQUE,permission VARCHAR(100),sort_order INT DEFAULT 0,status INT DEFAULT 1)");
        jdbc.execute("CREATE TABLE sys_role_menu(role_id BIGINT,menu_id BIGINT,PRIMARY KEY(role_id,menu_id))");
        jdbc.update("INSERT INTO sys_menu(menu_name,path,permission) VALUES('菜单管理','/menus','menus:manage')");
        Long child = jdbc.queryForObject("SELECT menu_id FROM sys_menu WHERE path='/menus'", Long.class);
        jdbc.update("INSERT INTO sys_role_menu VALUES(1,?)",child);
        jdbc.update("INSERT INTO sys_menu(menu_name,path,permission) VALUES('客户管理','/customers','')");
        var migration = new MenuSchemaMigration(jdbc);
        migration.run(null);
        assertThat(jdbc.queryForObject("SELECT icon FROM sys_menu WHERE path='/customers'",String.class)).isEqualTo("User");
        assertThat(jdbc.queryForObject("SELECT component FROM sys_menu WHERE path='/customers'",String.class)).isEqualTo("wms/customer/index");
        Long parent = jdbc.queryForObject("SELECT menu_id FROM sys_menu WHERE path='/system'",Long.class);
        assertThat(jdbc.queryForObject("SELECT parent_id FROM sys_menu WHERE menu_id=?",Long.class,child)).isEqualTo(parent);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM sys_role_menu WHERE role_id=1 AND menu_id=?",Integer.class,parent)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT menu_type FROM sys_menu WHERE menu_id=?",String.class,parent)).isEqualTo("D");
        jdbc.update("UPDATE sys_menu SET icon='Document',component='' WHERE menu_id=?", child);
        migration.run(null);
        assertThat(jdbc.queryForObject("SELECT icon FROM sys_menu WHERE menu_id=?",String.class,child)).isEqualTo("Document");
        assertThat(jdbc.queryForObject("SELECT component FROM sys_menu WHERE menu_id=?",String.class,child)).isEqualTo("system/menu/index");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM sys_menu WHERE path='/system'",Integer.class)).isEqualTo(1);
    }
}
