package org.example.enums;

import org.example.common.ResponseCode;

public enum BaseCode implements ResponseCode {
  SUCCESS(200, "ok"),
  SYSTEM_MENU_PROTECTED(40304, "系统管理菜单不能删除、停用或变更路径权限"),
  FORBIDDEN(40302, "没有访问权限"),
  ADMIN_PROTECTED(40303, "超级管理员账号和角色不可修改"),
  RESOURCE_NOT_FOUND(40402, "资源不存在"),
  DUPLICATE_RESOURCE(40901, "名称或编码已存在"),
  MENU_HAS_CHILDREN(40902, "请先删除子菜单"),
  INVALID_ARGUMENT(40001, "请求参数无效"),
  INVALID_CREDENTIALS(40101, "用户名或密码错误"),
  UNAUTHORIZED(40102, "认证失败，请重新登录"),
  USER_DISABLED(40301, "用户已停用"),
  USER_NOT_FOUND(40401, "用户不存在");

  private final Integer code;
  private final String msg;

  BaseCode(Integer code, String msg) {
    this.code = code;
    this.msg = msg;
  }

  @Override
  public Integer getCode() {
    return this.code;
  }

  @Override
  public String getMsg() {
    return this.msg == null ? "" : this.msg;
  }

  public static String getMsg(Integer code) {
    BaseCode baseCode = getRc(code);
    return baseCode == null ? "" : baseCode.getMsg();
  }

  public static BaseCode getRc(Integer code) {
    for (BaseCode baseCode : values()) {
      if (baseCode.code.equals(code)) {
        return baseCode;
      }
    }
    return null;
  }
}
