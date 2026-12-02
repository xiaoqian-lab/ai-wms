package org.example.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.example.dto.*;
import org.example.entity.*;
import org.example.enums.BaseCode;
import org.example.exception.UserException;
import org.example.mapper.*;
import org.example.vo.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RbacService {
  private final UserMapper users;
  private final RoleMapper roles;
  private final MenuMapper menus;
  private final RbacMapper links;
  private final PasswordEncoder encoder;

  private void check(boolean valid) {
    if (!valid) throw new UserException(BaseCode.INVALID_ARGUMENT);
  }

  private boolean text(String s, int max) {
    return s != null && !s.isBlank() && s.length() <= max;
  }

  private void status(Integer s) {
    check(s != null && (s == 0 || s == 1));
  }

  public User user(Long id) {
    check(id != null && id > 0);
    User user = users.selectById(id);
    if (user == null) throw new UserException(BaseCode.USER_NOT_FOUND);
    return user;
  }

  public boolean isAdmin(Long id) {
    return links.isAdmin(id) > 0;
  }

  public List<Menu> allMenus() {
    return menus.selectList(
        new LambdaQueryWrapper<Menu>().orderByAsc(Menu::getSortOrder).orderByAsc(Menu::getMenuId));
  }

  public List<Role> allRoles() {
    return roles.selectList(new LambdaQueryWrapper<Role>().orderByAsc(Role::getSortOrder).orderByAsc(Role::getRoleId));
  }

  public List<User> allUsers(String name) {
    check(name == null || text(name, 64));
    return users.selectList(
        new LambdaQueryWrapper<User>()
            .like(name != null, User::getUserName, name)
            .orderByAsc(User::getUserId));
  }

  public List<Long> userRoles(Long id) {
    user(id);
    return links.userRoles(id);
  }

  public List<Long> roleMenus(Long id) {
    role(id);
    return links.roleMenus(id);
  }

  public List<Menu> userMenus(Long id) {
    List<Menu> all = allMenus();
    Set<Long> allowed =
        new HashSet<>(
            isAdmin(id) ? all.stream().map(Menu::getMenuId).toList() : links.grantedMenus(id));
    Map<Long, Menu> byId = new HashMap<>();
    all.forEach(m -> byId.put(m.getMenuId(), m));
    return all.stream()
        .filter(
            m -> {
              if (!allowed.contains(m.getMenuId())) return false;
              Set<Long> seen = new HashSet<>();
              while (m != null) {
                if (!Integer.valueOf(1).equals(m.getStatus()) || !seen.add(m.getMenuId()))
                  return false;
                if (m.getParentId() == 0) return true;
                m = byId.get(m.getParentId());
              }
              return false;
            })
        .toList();
  }

  public CurrentUserVo current(Long id) {
    User u = user(id);
    return new CurrentUserVo(id, u.getUserName(), isAdmin(id), userMenus(id));
  }

  public boolean hasPermission(Authentication auth, String permission) {
    if (auth == null || !(auth.getPrincipal() instanceof LoginUser lu)) return false;
    User u = users.selectById(lu.getUserId());
    return u != null
        && Integer.valueOf(1).equals(u.getStatus())
        && (isAdmin(u.getUserId())
            || userMenus(u.getUserId()).stream()
                .anyMatch(m -> permission.equals(m.getPermission())));
  }

  private Role role(Long id) {
    check(id != null && id > 0);
    Role r = roles.selectById(id);
    if (r == null) throw new UserException(BaseCode.RESOURCE_NOT_FOUND);
    return r;
  }

  private Set<Long> ids(List<Long> ids) {
    check(ids != null && !ids.contains(null));
    return new LinkedHashSet<>(ids);
  }

  @Transactional
  public void initializeAdmin(String password) {
    if (users.selectCount(new LambdaQueryWrapper<User>().eq(User::getUserName, "admin")) > 0)
      return;
    check(
        password != null
            && !password.isBlank()
            && password.length() >= 8
            && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72);
    Role role =
        allRoles().stream().filter(r -> "admin".equals(r.getRoleCode())).findFirst().orElseThrow();
    User admin = new User();
    admin.setUserName("admin");
    admin.setPasswordHash(encoder.encode(password));
    admin.setStatus(1);
    users.insert(admin);
    links.addUserRole(admin.getUserId(), role.getRoleId());
  }

  @Transactional
  public User saveUser(Long id, UserSaveDto dto) {
    check(dto != null && text(dto.getUsername(), 64));
    status(dto.getStatus());
    User u = id == null ? new User() : user(id);
    if (id != null && isAdmin(id)) throw new UserException(BaseCode.ADMIN_PROTECTED);
    Set<Long> roleIds = ids(dto.getRoleIds());
    roleIds.forEach(this::role);
    if (roleIds.stream().anyMatch(r -> "admin".equals(role(r).getRoleCode()))) {
      var auth =
          org.springframework.security.core.context.SecurityContextHolder.getContext()
              .getAuthentication();
      if (auth == null
          || !(auth.getPrincipal() instanceof LoginUser lu)
          || !isAdmin(lu.getUserId())) throw new UserException(BaseCode.FORBIDDEN);
    }
    if (users.selectCount(
            new LambdaQueryWrapper<User>()
                .eq(User::getUserName, dto.getUsername())
                .ne(id != null, User::getUserId, id))
        > 0) throw new UserException(BaseCode.DUPLICATE_RESOURCE);
    if (id == null || (dto.getPassword() != null && !dto.getPassword().isEmpty())) {
      check(
          dto.getPassword() != null
              && !dto.getPassword().isBlank()
              && dto.getPassword().length() >= 8
              && dto.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72);
      u.setPasswordHash(encoder.encode(dto.getPassword()));
    }
    u.setUserName(dto.getUsername());
    u.setStatus(dto.getStatus());
    if (id == null) users.insert(u);
    else users.updateById(u);
    links.clearUserRoles(u.getUserId());
    roleIds.forEach(r -> links.addUserRole(u.getUserId(), r));
    return u;
  }

  @Transactional
  public void deleteUser(Long id) {
    user(id);
    if (isAdmin(id)) throw new UserException(BaseCode.ADMIN_PROTECTED);
    links.clearUserRoles(id);
    users.deleteById(id);
  }

  @Transactional
  public Role saveRole(Long id, RoleSaveDto dto) {
    check(
        dto != null
            && text(dto.getRoleName(), 64)
            && (dto.getSortOrder() == null || dto.getSortOrder() >= 0 && dto.getSortOrder() <= 9999)
            && (dto.getRoleCode() == null || text(dto.getRoleCode(), 64)
                && dto.getRoleCode().matches("[a-zA-Z][a-zA-Z0-9_:-]*"))
            && (dto.getRemark() == null || dto.getRemark().length() <= 500));
    status(dto.getStatus());
    Role r = id == null ? new Role() : role(id);
    String roleCode = dto.getRoleCode() != null ? dto.getRoleCode()
        : id == null ? "role_" + java.util.UUID.randomUUID().toString().replace("-", "") : r.getRoleCode();
    if ("admin".equals(r.getRoleCode()) || "admin".equals(roleCode))
      throw new UserException(BaseCode.ADMIN_PROTECTED);
    if (roles.selectCount(new LambdaQueryWrapper<Role>().eq(Role::getRoleCode, roleCode)
        .ne(id != null, Role::getRoleId, id)) > 0) throw new UserException(BaseCode.DUPLICATE_RESOURCE);
    Set<Long> selected = ids(dto.getMenuIds());
    Map<Long, Menu> all = new HashMap<>();
    allMenus().forEach(m -> all.put(m.getMenuId(), m));
    // 授权子菜单时自动包含祖先，确保导航完整。
    for (Long menuId : new ArrayList<>(selected)) {
      Menu m = all.get(menuId);
      check(m != null);
      Set<Long> seen = new HashSet<>();
      while (m.getParentId() != 0) {
        check(seen.add(m.getMenuId()));
        m = all.get(m.getParentId());
        check(m != null);
        selected.add(m.getMenuId());
      }
    }
    r.setRoleName(dto.getRoleName());
    r.setRoleCode(roleCode);
    r.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
    r.setRemark(dto.getRemark());
    r.setStatus(dto.getStatus());
    if (id == null) roles.insert(r);
    else roles.updateById(r);
    links.clearRoleMenus(r.getRoleId());
    selected.forEach(m -> links.addRoleMenu(r.getRoleId(), m));
    return r;
  }

  @Transactional
  public void deleteRole(Long id) {
    Role r = role(id);
    if ("admin".equals(r.getRoleCode())) throw new UserException(BaseCode.ADMIN_PROTECTED);
    links.clearRoleUsers(id);
    links.clearRoleMenus(id);
    roles.deleteById(id);
  }

  @Transactional
  public Menu saveMenu(Long id, Menu input) {
    check(
        input != null
            && text(input.getMenuName(), 64)
            && text(input.getPath(), 200)
            && input.getPath().matches("/(?!/)[a-zA-Z0-9/_-]+")
            && !Set.of("/login", "/register", "/index").contains(input.getPath()));
    check(input.getPermission() == null || input.getPermission().length() <= 100);
    String menuType = input.getMenuType() == null ? "M" : input.getMenuType();
    check(Set.of("D", "M").contains(menuType));
    check(input.getIcon() == null || input.getIcon().matches("[A-Za-z0-9]{0,64}"));
    check(input.getComponent() == null || input.getComponent().isEmpty()
        || input.getComponent().matches("[a-zA-Z0-9_-]+(/[a-zA-Z0-9_-]+)*"));
    check(!"D".equals(menuType) || input.getComponent() == null || input.getComponent().isBlank());
    check(input.getComponent() == null || input.getComponent().length() <= 200);
    status(input.getStatus());
    check(input.getParentId() != null && input.getParentId() >= 0 && input.getSortOrder() != null);
    if (id != null) {
      Menu old = menus.selectById(id);
      check(old != null);
      if (Set.of("/users", "/roles", "/menus").contains(old.getPath())
          && (!old.getPath().equals(input.getPath())
              || !Objects.equals(old.getPermission(), input.getPermission())
              || input.getStatus() != 1
              || !Objects.equals(input.getParentId(), old.getParentId())
              || !"M".equals(menuType))) throw new UserException(BaseCode.SYSTEM_MENU_PROTECTED);
    }
    if (menus.selectCount(
            new LambdaQueryWrapper<Menu>()
                .eq(Menu::getPath, input.getPath())
                .ne(id != null, Menu::getMenuId, id))
        > 0) throw new UserException(BaseCode.DUPLICATE_RESOURCE);
    Set<Long> seen = new HashSet<>();
    if (id != null) seen.add(id);
    if (input.getParentId() != 0) {
      Menu directParent = menus.selectById(input.getParentId());
      check(directParent != null && "D".equals(directParent.getMenuType()));
    }
    if (id != null && "M".equals(menuType)) {
      check(menus.selectCount(new LambdaQueryWrapper<Menu>().eq(Menu::getParentId, id)) == 0);
    }
    Long parent = input.getParentId();
    while (parent != 0) {
      check(seen.add(parent));
      Menu m = menus.selectById(parent);
      check(m != null);
      parent = m.getParentId();
    }
    Menu m = new Menu();
    m.setMenuId(id);
    m.setMenuName(input.getMenuName());
    m.setPath(input.getPath());
    m.setParentId(input.getParentId());
    m.setPermission(input.getPermission());
    check(input.getSortOrder() >= 0);
    m.setSortOrder(input.getSortOrder());
    m.setMenuType(menuType);
    m.setIcon(input.getIcon() == null ? "" : input.getIcon());
    m.setComponent("D".equals(menuType) || input.getComponent() == null ? "" : input.getComponent());
    m.setStatus(input.getStatus());
    if (id == null) menus.insert(m);
    else menus.updateById(m);
    return m;
  }

  @Transactional
  public void deleteMenu(Long id) {
    check(id != null && menus.selectById(id) != null);
    if (Set.of("/users", "/roles", "/menus").contains(menus.selectById(id).getPath()))
      throw new UserException(BaseCode.SYSTEM_MENU_PROTECTED);
    if (menus.selectCount(new LambdaQueryWrapper<Menu>().eq(Menu::getParentId, id)) > 0)
      throw new UserException(BaseCode.MENU_HAS_CHILDREN);
    links.clearMenuRoles(id);
    menus.deleteById(id);
  }
}
