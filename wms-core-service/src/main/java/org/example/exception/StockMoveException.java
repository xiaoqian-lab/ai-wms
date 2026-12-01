package org.example.exception;

import org.example.enums.BaseCode;

/** 移库单业务异常。 */
public class StockMoveException extends BusinessException {
    public StockMoveException(BaseCode baseCode) {
        super(baseCode);
    }

    public StockMoveException(BaseCode baseCode, String message) {
        super(baseCode, message);
    }
}
