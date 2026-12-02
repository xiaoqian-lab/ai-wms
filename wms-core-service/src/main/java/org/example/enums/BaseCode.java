package org.example.enums;

import org.example.common.ResponseCode;

public enum BaseCode implements ResponseCode {

    SUCCESS(0, "OK"),
    INVALID_ARGUMENT(40001, "请求参数无效"),
    UNAUTHORIZED(40101, "未登录或登录已过期"),
    SUPPLIER_NOT_FOUND(40401, "供应商不存在"),
    SUPPLIER_CODE_EXISTS(40002, "供应商编码已存在"),
    CUSTOMER_NOT_FOUND(40402, "客户不存在"),
    GOODS_CATEGORY_NOT_FOUND(40403, "商品分类不存在"),
    GOODS_CATEGORY_HAS_CHILDREN(40003, "存在子分类，不能删除"),
    GOODS_CATEGORY_NAME_EXISTS(40004, "同一父级下分类名称已存在"),
    GOODS_NOT_FOUND(40404, "商品不存在"),
    GOODS_CODE_EXISTS(40005, "商品编码已存在"),
    GOODS_CATEGORY_HAS_GOODS(40006, "分类下存在商品，不能删除"),
    WAREHOUSE_NOT_FOUND(40405, "仓库不存在"),
    WAREHOUSE_CODE_EXISTS(40007, "仓库编码已存在"),
    WAREHOUSE_HAS_AREAS(40008, "仓库下存在库区，不能删除"),
    AREA_NOT_FOUND(40406, "库区不存在"),
    AREA_CODE_EXISTS(40009, "仓库内库区编码已存在"),
    AREA_HAS_LOCATIONS(40010, "库区下存在库位，不能删除"),
    LOCATION_NOT_FOUND(40407, "库位不存在"),
    LOCATION_CODE_EXISTS(40011, "库区内库位编码已存在"),
    STOCK_IN_NOT_FOUND(40408, "入库单不存在"),
    STOCK_OUT_NOT_FOUND(40409, "出库单不存在"),
    STOCK_ADJUST_NOT_FOUND(40410, "库存调整单不存在"),
    STOCK_MOVE_NOT_FOUND(40411, "移库单不存在"),
    STOCK_CHECK_NOT_FOUND(40412, "盘点单不存在"),
    STOCK_FREEZE_NOT_FOUND(40413, "冻结记录不存在"),
    FILE_TOO_LARGE(41301, "文件过大，请上传不超过5MB的Excel文件"),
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
