package org.example.exception;

import org.example.enums.BaseCode;

public class StockCheckException extends BusinessException {
    public StockCheckException(BaseCode code) { super(code); }
    public StockCheckException(String message) { super(BaseCode.INVALID_ARGUMENT, message); }
}
