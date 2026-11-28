package org.example.enums;

public enum BaseCode {

    SUCCESS(0, "OK"),
    INVALID_ARGUMENT(40001, "请求参数无效"),
    SUPPLIER_NOT_FOUND(40401, "供应商不存在"),
    SUPPLIER_CODE_EXISTS(40002, "供应商编码已存在"),
    SYSTEM_ERROR(-1, "系统异常，请稍后重试"),
    ;

    private final Integer code;

    private String msg = "";

    BaseCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg == null ? "" : this.msg;
    }

    public static String getMsg(Integer code) {
        for (BaseCode re : BaseCode.values()) {
            if (re.code.intValue() == code.intValue()) {
                return re.msg;
            }
        }
        return "";
    }

    public static BaseCode getRc(Integer code) {
        for (BaseCode re : BaseCode.values()) {
            if (re.code.intValue() == code.intValue()) {
                return re;
            }
        }
        return null;
    }
}
