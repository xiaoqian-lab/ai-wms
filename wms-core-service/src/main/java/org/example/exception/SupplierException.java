package org.example.exception;

import org.example.enums.BaseCode;

/**
 * 供应商模块业务异常，所有供应商相关错误统一使用本类，通过 {@link BaseCode} 区分。
 */
public class SupplierException extends BusinessException {

    public SupplierException(BaseCode baseCode) {
        super(baseCode);
    }

    public SupplierException(BaseCode baseCode, String message) {
        super(baseCode, message);
    }
}
