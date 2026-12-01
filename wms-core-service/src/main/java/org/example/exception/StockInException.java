package org.example.exception;

import org.example.enums.BaseCode;

/** 入库单业务异常。 */
public class StockInException extends BusinessException {
    public StockInException(BaseCode baseCode) {
        super(baseCode);
    }

    public StockInException(BaseCode baseCode, String message) {
        super(baseCode, message);
    }
}
