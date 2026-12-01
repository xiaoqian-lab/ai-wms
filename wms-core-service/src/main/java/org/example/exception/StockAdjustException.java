package org.example.exception;

import org.example.enums.BaseCode;

/** 库存调整单业务异常。 */
public class StockAdjustException extends BusinessException {
    public StockAdjustException(BaseCode baseCode) {
        super(baseCode);
    }

    public StockAdjustException(BaseCode baseCode, String message) {
        super(baseCode, message);
    }
}
