package org.example.exception;

import lombok.Getter;
import org.example.enums.BaseCode;

/**
 * 业务异常基类，携带业务码与提示信息。
 * 各模块（如供应商、商品）定义自己的异常类继承本类，并复用 {@link BaseCode} 区分错误类型。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final BaseCode baseCode;

    public BusinessException(BaseCode baseCode) {
        super(baseCode.getMsg());
        this.baseCode = baseCode;
    }

    public BusinessException(BaseCode baseCode, String message) {
        super(message);
        this.baseCode = baseCode;
    }
}
