package org.example.exception;

import org.example.enums.BaseCode;

/** 出库单业务异常。 */
public class StockOutException extends BusinessException {
    public StockOutException(BaseCode baseCode) {
        super(baseCode);
    }

    public StockOutException(BaseCode baseCode, String message) {
        super(baseCode, message);
    }
}
