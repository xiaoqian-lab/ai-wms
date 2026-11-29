package org.example.service;

import org.example.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "token.secret=test-only-signing-key-with-at-least-32-bytes",
        "spring.datasource.url=jdbc:h2:mem:user_lookup;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    @Sql(scripts = "file:../sql/create_user_table.sql",
            statements = "INSERT INTO sys_user (username, password) VALUES ('warehouse', 'test-hash')")
    void looksUpTheFullUsernameAgainstTheUserSchema() {
        User user = userService.selectUserByUserName("warehouse");

        assertThat(user).isNotNull();
        assertThat(user.getUserName()).isEqualTo("warehouse");
        assertThat(user.getPasswordHash()).isEqualTo("test-hash");
        assertThat(userService.selectUserByUserName("ware")).isNull();
        assertThat(userService.selectUserByUserName(" ")).isNull();
        assertThat(userService.selectUserByUserName(null)).isNull();
    }
}
