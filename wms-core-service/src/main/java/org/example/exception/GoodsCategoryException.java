package org.example.exception;

import org.example.enums.BaseCode;

public class GoodsCategoryException extends BusinessException {
    public GoodsCategoryException(BaseCode code) {
        super(code);
    }

    public GoodsCategoryException(BaseCode code, String message) {
        super(code, message);
    }
}
