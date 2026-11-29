package org.example.exception;

import org.example.enums.BaseCode;

/**
 * 商品模块业务异常，所有商品相关错误统一使用本类，通过 {@link BaseCode} 区分。
 */
public class GoodsException extends BusinessException {

    public GoodsException(BaseCode baseCode) {
        super(baseCode);
    }

    public GoodsException(BaseCode baseCode, String message) {
        super(baseCode, message);
    }
}
