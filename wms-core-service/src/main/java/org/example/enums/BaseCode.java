package org.example.enums;

import org.example.common.ResponseCode;

public enum BaseCode implements ResponseCode {

    SUCCESS(0, "OK"),
    INVALID_ARGUMENT(40001, "请求参数无效"),
    SUPPLIER_NOT_FOUND(40401, "供应商不存在"),
    SUPPLIER_CODE_EXISTS(40002, "供应商编码已存在"),
    SYSTEM_ERROR(-1, "系统异常，请稍后重试"),
    ;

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
