package org.example.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.example.entity.User;
import org.example.mapper.*;
import org.example.utils.TokenUtil;
import org.example.vo.LoginUser;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    properties = {
        "token.secret=test-only-signing-key-with-at-least-32-bytes",
      "spring.datasource.url=jdbc:h2:mem:rbac;MODE=MySQL",
      "spring.datasource.driver-class-name=org.h2.Driver",
      "spring.datasource.username=sa",
      "spring.datasource.password="
    })
@AutoConfigureMockMvc
@Transactional
class RbacIntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired UserMapper users;
  @Autowired RoleMapper roles;
  @Autowired MenuMapper menus;
  @Autowired RbacMapper links;
  @Autowired TokenUtil tokens;
  @Autowired ObjectMapper json;
  String admin;
  Long adminId;

  @BeforeEach
  void setup() {
    User u = new User();
    u.setUserName("admin");
    u.setPasswordHash("unused");
    u.setStatus(1);
    users.insert(u);
    adminId = u.getUserId();
    links.addUserRole(
        u.getUserId(),
        roles.selectList(null).stream()
            .filter(r -> r.getRoleCode().equals("admin"))
            .findFirst()
            .orElseThrow()
            .getRoleId());
    admin = tokens.createToken(new LoginUser(u.getUserId(), u));
  }

  String postData(String path, String body) throws Exception {
    return mvc.perform(
            post(path)
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();
  }

  @Test
  void isolatesMenusAndAppliesRoleChangesWithoutNewToken() throws Exception {
    Long menuId =
        menus.selectList(null).stream()
            .filter(m -> m.getPath().equals("/menus"))
            .findFirst()
            .orElseThrow()
            .getMenuId();
    Long roleId =
        json.readTree(
                postData(
                    "/api/roles",
                    "{\"roleName\":\"菜单操作员\",\"roleCode\":\"menu_operator\",\"status\":1,\"menuIds\":["
                        + menuId
                        + "]}"))
            .get("data")
            .get("roleId")
            .asLong();
    String userBody =
        "{\"username\":\"operator\",\"password\":\"test-password\",\"status\":1,\"roleIds\":["
            + roleId
            + "]}";
    Long userId =
        json.readTree(postData("/api/users", userBody)).get("data").get("userId").asLong();
    String response =
        mvc.perform(
                post("/api/sessions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"operator\",\"password\":\"test-password\"}"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    String token = json.readTree(response).get("token").asText();
    mvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.menus.length()").value(2))
        .andExpect(jsonPath("$.data.menus[*].path").value(org.hamcrest.Matchers.hasItems("/menus", "/system")));
    mvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden());
    mvc.perform(get("/api/menus").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk());
    mvc.perform(
            put("/api/roles/" + roleId)
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"roleName\":\"菜单操作员\",\"roleCode\":\"menu_operator\",\"status\":0,\"menuIds\":["
                        + menuId
                        + "]}"))
        .andExpect(status().isOk());
    mvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
        .andExpect(jsonPath("$.data.menus").isEmpty());
    mvc.perform(get("/api/menus").header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden());
    mvc.perform(
            put("/api/users/" + userId)
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"username\":\"operator\",\"password\":\"\",\"status\":0,\"roleIds\":[]}"))
        .andExpect(status().isOk());
    mvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void rejectsCyclesAndProtectsAdminAndAnonymousAccess() throws Exception {
    mvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
    mvc.perform(delete("/api/users/" + adminId).header("Authorization", "Bearer " + admin))
        .andExpect(status().isForbidden());
    String a =
        "{\"menuName\":\"工作区\",\"menuType\":\"D\",\"parentId\":0,\"path\":\"/workspace\",\"permission\":\"\",\"sortOrder\":40,\"status\":1}";
    Long parent = json.readTree(postData("/api/menus", a)).get("data").get("menuId").asLong();
    String b =
        "{\"menuName\":\"子菜单\",\"menuType\":\"D\",\"parentId\":"
            + parent
            + ",\"path\":\"/workspace/child\",\"sortOrder\":1,\"status\":1}";
    Long child = json.readTree(postData("/api/menus", b)).get("data").get("menuId").asLong();
    mvc.perform(
            put("/api/menus/" + parent)
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(a.replace("\"parentId\":0", "\"parentId\":" + child)))
        .andExpect(status().isBadRequest());
    mvc.perform(delete("/api/menus/" + parent).header("Authorization", "Bearer " + admin))
        .andExpect(status().isConflict());
    mvc.perform(get("/api/users/" + adminId).header("Authorization", "Bearer " + admin))
        .andExpect(jsonPath("$.data.passwordHash").doesNotExist());
  }

  @Test
  void includesAncestorsAndRemovesDeletedGrants() throws Exception {
    Long parent =
        json.readTree(
                postData(
                    "/api/menus",
                    "{\"menuName\":\"仓库\",\"menuType\":\"D\",\"parentId\":0,\"path\":\"/warehouse\",\"sortOrder\":50,\"status\":1}"))
            .get("data")
            .get("menuId")
            .asLong();
    Long child =
        json.readTree(
                postData(
                    "/api/menus",
                    "{\"menuName\":\"库存\",\"parentId\":"
                        + parent
                        + ",\"path\":\"/warehouse/stock\",\"sortOrder\":1,\"status\":1}"))
            .get("data")
            .get("menuId")
            .asLong();
    Long role =
        json.readTree(
                postData(
                    "/api/roles",
                    "{\"roleName\":\"仓库员工\",\"roleCode\":\"stock\",\"status\":1,\"menuIds\":["
                        + child
                        + "]}"))
            .get("data")
            .get("roleId")
            .asLong();
    assertThat(links.roleMenus(role)).containsExactlyInAnyOrder(parent, child);
    Long uid =
        json.readTree(
                postData(
                    "/api/users",
                    "{\"username\":\"stock_user\",\"password\":\"test-password\",\"status\":1,\"roleIds\":["
                        + role
                        + "]}"))
            .get("data")
            .get("userId")
            .asLong();
    String token = tokens.createToken(new LoginUser(uid, users.selectById(uid)));
    mvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
        .andExpect(jsonPath("$.data.menus.length()").value(2));
    mvc.perform(delete("/api/menus/" + child).header("Authorization", "Bearer " + admin))
        .andExpect(status().isOk());
    assertThat(links.roleMenus(role)).containsExactly(parent);
    mvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
        .andExpect(jsonPath("$.data.menus.length()").value(1));
    Long system =
        menus.selectList(null).stream()
            .filter(m -> m.getPath().equals("/menus"))
            .findFirst()
            .orElseThrow()
            .getMenuId();
    mvc.perform(delete("/api/menus/" + system).header("Authorization", "Bearer " + admin))
        .andExpect(status().isForbidden());
  }
  @Test
  void savesMenuDisplayFieldsAndRejectsInvalidParents() throws Exception {
    Long parent = json.readTree(postData("/api/menus",
        "{\"menuName\":\"基础目录\",\"path\":\"/test-directory\",\"parentId\":0,\"menuType\":\"D\",\"icon\":\"Folder\",\"sortOrder\":2,\"status\":1}"))
        .get("data").get("menuId").asLong();
    String childBody = "{\"menuName\":\"业务菜单\",\"path\":\"/test-business\",\"parentId\":"+parent+
        ",\"menuType\":\"M\",\"icon\":\"OfficeBuilding\",\"component\":\"wms/supplier/index\",\"sortOrder\":1,\"status\":1}";
    Long child = json.readTree(postData("/api/menus", childBody)).get("data").get("menuId").asLong();
    assertThat(menus.selectById(child).getIcon()).isEqualTo("OfficeBuilding");
    assertThat(menus.selectById(child).getComponent()).isEqualTo("wms/supplier/index");
    assertThat(menus.selectById(child).getMenuType()).isEqualTo("M");
    mvc.perform(post("/api/menus").header("Authorization", "Bearer " + admin).contentType(MediaType.APPLICATION_JSON)
        .content(childBody.replace("/test-business", "/invalid-parent").replace("\"parentId\":"+parent, "\"parentId\":"+child)))
        .andExpect(status().isBadRequest());
    mvc.perform(post("/api/menus").header("Authorization", "Bearer " + admin).contentType(MediaType.APPLICATION_JSON)
        .content(childBody.replace("/test-business", "/invalid-component").replace("wms/supplier/index", "../secret")))
        .andExpect(status().isBadRequest());
    mvc.perform(put("/api/menus/"+parent).header("Authorization", "Bearer " + admin).contentType(MediaType.APPLICATION_JSON)
        .content("{\"menuName\":\"基础目录\",\"path\":\"/test-directory\",\"parentId\":0,\"menuType\":\"M\",\"sortOrder\":2,\"status\":1}"))
        .andExpect(status().isBadRequest());
  }

}
