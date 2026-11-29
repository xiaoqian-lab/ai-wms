package org.example.exception;

import org.example.enums.BaseCode;

/**
 * 仓库模块业务异常，所有仓库相关错误统一使用本类，通过 {@link BaseCode} 区分。
 */
public class WarehouseException extends BusinessException {

    public WarehouseException(BaseCode baseCode) {
        super(baseCode);
    }

    public WarehouseException(BaseCode baseCode, String message) {
        super(baseCode, message);
    }
}
