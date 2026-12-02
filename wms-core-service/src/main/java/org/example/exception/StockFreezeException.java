package org.example.exception;

import org.example.enums.BaseCode;

/** 库存冻结业务异常。 */
public class StockFreezeException extends BusinessException {
    public StockFreezeException(BaseCode baseCode) {
        super(baseCode);
    }

    public StockFreezeException(BaseCode baseCode, String message) {
        super(baseCode, message);
    }
}
