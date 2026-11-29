package org.example.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.dto.*;
import org.example.entity.*;
import org.example.enums.BaseCode;
import org.example.service.RbacService;
import org.example.vo.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class RbacController {
  private final RbacService rbacService;

  @GetMapping("/me")
  public ApiResponse<CurrentUserVo> me(@AuthenticationPrincipal LoginUser user) {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.current(user.getUserId()));
  }

  @GetMapping("/users")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'users:manage')")
  public ApiResponse<List<User>> users(@RequestParam(required = false) String userName) {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.allUsers(userName));
  }

  @GetMapping("/users/{id}")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'users:manage')")
  public ApiResponse<User> user(@PathVariable Long id) {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.user(id));
  }

  @GetMapping("/users/{id}/roles")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'users:manage')")
  public ApiResponse<List<Long>> userRoles(@PathVariable Long id) {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.userRoles(id));
  }

  @PostMapping("/users")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'users:manage')")
  public ApiResponse<User> addUser(@RequestBody UserSaveDto dto) {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.saveUser(null, dto));
  }

  @PutMapping("/users/{id}")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'users:manage')")
  public ApiResponse<User> updateUser(@PathVariable Long id, @RequestBody UserSaveDto dto) {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.saveUser(id, dto));
  }

  @DeleteMapping("/users/{id}")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'users:manage')")
  public ApiResponse<Void> deleteUser(@PathVariable Long id) {
    rbacService.deleteUser(id);
    return ApiResponse.ok(BaseCode.SUCCESS, null);
  }

  @GetMapping("/roles")
  @PreAuthorize(
      "@rbacService.hasPermission(authentication, 'roles:manage') or"
          + " @rbacService.hasPermission(authentication, 'users:manage')")
  public ApiResponse<List<Role>> roles() {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.allRoles());
  }

  @GetMapping("/roles/{id}/menus")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'roles:manage')")
  public ApiResponse<List<Long>> roleMenus(@PathVariable Long id) {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.roleMenus(id));
  }

  @PostMapping("/roles")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'roles:manage')")
  public ApiResponse<Role> addRole(@RequestBody RoleSaveDto dto) {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.saveRole(null, dto));
  }

  @PutMapping("/roles/{id}")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'roles:manage')")
  public ApiResponse<Role> updateRole(@PathVariable Long id, @RequestBody RoleSaveDto dto) {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.saveRole(id, dto));
  }

  @DeleteMapping("/roles/{id}")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'roles:manage')")
  public ApiResponse<Void> deleteRole(@PathVariable Long id) {
    rbacService.deleteRole(id);
    return ApiResponse.ok(BaseCode.SUCCESS, null);
  }

  @GetMapping("/menus")
  @PreAuthorize(
      "@rbacService.hasPermission(authentication, 'menus:manage') or"
          + " @rbacService.hasPermission(authentication, 'roles:manage')")
  public ApiResponse<List<Menu>> menus() {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.allMenus());
  }

  @PostMapping("/menus")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'menus:manage')")
  public ApiResponse<Menu> addMenu(@RequestBody Menu dto) {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.saveMenu(null, dto));
  }

  @PutMapping("/menus/{id}")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'menus:manage')")
  public ApiResponse<Menu> updateMenu(@PathVariable Long id, @RequestBody Menu dto) {
    return ApiResponse.ok(BaseCode.SUCCESS, rbacService.saveMenu(id, dto));
  }

  @DeleteMapping("/menus/{id}")
  @PreAuthorize("@rbacService.hasPermission(authentication, 'menus:manage')")
  public ApiResponse<Void> deleteMenu(@PathVariable Long id) {
    rbacService.deleteMenu(id);
    return ApiResponse.ok(BaseCode.SUCCESS, null);
  }
}
