package org.example.exception;

import org.example.enums.BaseCode;

/**
 * 客户模块业务异常，所有客户相关错误统一使用本类，通过 {@link BaseCode} 区分。
 */
public class CustomerException extends BusinessException {

    public CustomerException(BaseCode baseCode) {
        super(baseCode);
    }

    public CustomerException(BaseCode baseCode, String message) {
        super(baseCode, message);
    }
}
