package org.example.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.example.entity.User;
import org.example.mapper.RbacMapper;
import org.example.mapper.RoleMapper;
import org.example.mapper.UserMapper;
import org.example.utils.TokenUtil;
import org.example.vo.LoginUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(
    properties = {
        "token.secret=test-only-signing-key-with-at-least-32-bytes",
      "spring.datasource.url=jdbc:h2:mem:user_api;MODE=MySQL",
      "spring.datasource.driver-class-name=org.h2.Driver",
      "spring.datasource.username=sa",
      "spring.datasource.password="
    })
@AutoConfigureMockMvc
@Transactional
@Sql(
    scripts = "file:../sql/create_user_table.sql",
    statements =
        "INSERT INTO sys_user (user_id, username, password) VALUES (100, 'warehouse', 'test-hash')")
class UserControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private UserMapper users;
  @Autowired private RoleMapper roles;
  @Autowired private RbacMapper links;
  @Autowired private TokenUtil tokens;
  private String token;

  @BeforeEach
  void authenticateAdministrator() {
    User admin = new User();
    admin.setUserName("test_admin");
    admin.setPasswordHash("unused");
    admin.setStatus(1);
    users.insert(admin);
    Long adminRole =
        roles.selectList(null).stream()
            .filter(r -> r.getRoleCode().equals("admin"))
            .findFirst()
            .orElseThrow()
            .getRoleId();
    links.addUserRole(admin.getUserId(), adminRole);
    token = tokens.createToken(new LoginUser(admin.getUserId(), admin));
  }

  private MockHttpServletRequestBuilder getAuthorized(String path) {
    return get(path).header("Authorization", "Bearer " + token);
  }

  @Test
  void returnsUserDetailsWithoutPasswordHash() throws Exception {
    mockMvc
        .perform(getAuthorized("/api/users/100"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value(200))
        .andExpect(jsonPath("$.data.userId").value(100))
        .andExpect(jsonPath("$.data.userName").value("warehouse"))
        .andExpect(jsonPath("$.data.status").value(1))
        .andExpect(jsonPath("$.data.createTime").exists())
        .andExpect(jsonPath("$.data.updateTime").exists())
        .andExpect(jsonPath("$.data.passwordHash").doesNotExist())
        .andExpect(jsonPath("$.data.password").doesNotExist());
  }

  @Test
  void returnsMatchingUsersOrEmptyList() throws Exception {
    mockMvc
        .perform(getAuthorized("/api/users").param("userName", "warehouse"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.length()").value(1))
        .andExpect(jsonPath("$.data[0].userName").value("warehouse"))
        .andExpect(jsonPath("$.data[0].passwordHash").doesNotExist());
    mockMvc
        .perform(getAuthorized("/api/users").param("userName", "missing"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").isEmpty());
  }

  @Test
  void returnsNotFoundForMissingUser() throws Exception {
    mockMvc
        .perform(getAuthorized("/api/users/999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value(40401))
        .andExpect(jsonPath("$.message").value("用户不存在"));
  }

  @Test
  void rejectsInvalidIdsAndUsernameFilters() throws Exception {
    for (String userId : new String[] {"0", "-1", "invalid"}) {
      mockMvc
          .perform(getAuthorized("/api/users/" + userId))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.code").value(40001));
    }
    mockMvc.perform(getAuthorized("/api/users")).andExpect(status().isOk());
    mockMvc
        .perform(getAuthorized("/api/users").param("userName", " "))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value(40001));
  }
}
