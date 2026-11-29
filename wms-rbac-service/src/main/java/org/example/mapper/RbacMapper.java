package org.example.mapper;

import java.util.List;
import org.apache.ibatis.annotations.*;

public interface RbacMapper {
  @Select("SELECT role_id FROM sys_user_role WHERE user_id=#{id}")
  List<Long> userRoles(Long id);

  @Select("SELECT menu_id FROM sys_role_menu WHERE role_id=#{id}")
  List<Long> roleMenus(Long id);

  @Select(
      "SELECT COUNT(*) FROM sys_user_role ur JOIN sys_role r ON r.role_id=ur.role_id WHERE"
          + " ur.user_id=#{id} AND r.role_code='admin' AND r.status=1")
  int isAdmin(Long id);

  @Select(
      "SELECT DISTINCT rm.menu_id FROM sys_user_role ur JOIN sys_role r ON r.role_id=ur.role_id"
          + " JOIN sys_role_menu rm ON rm.role_id=r.role_id WHERE ur.user_id=#{id} AND r.status=1")
  List<Long> grantedMenus(Long id);

  @Delete("DELETE FROM sys_user_role WHERE user_id=#{id}")
  void clearUserRoles(Long id);

  @Delete("DELETE FROM sys_user_role WHERE role_id=#{id}")
  void clearRoleUsers(Long id);

  @Delete("DELETE FROM sys_role_menu WHERE role_id=#{id}")
  void clearRoleMenus(Long id);

  @Delete("DELETE FROM sys_role_menu WHERE menu_id=#{id}")
  void clearMenuRoles(Long id);

  @Insert("INSERT INTO sys_user_role(user_id,role_id) VALUES(#{userId},#{roleId})")
  void addUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

  @Insert("INSERT INTO sys_role_menu(role_id,menu_id) VALUES(#{roleId},#{menuId})")
  void addRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);
}
