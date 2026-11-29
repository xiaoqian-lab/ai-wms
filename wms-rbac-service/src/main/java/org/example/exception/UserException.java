package org.example.exception;

import lombok.Getter;
import org.example.enums.BaseCode;

@Getter
public class UserException extends RuntimeException {
    private final BaseCode baseCode;

    public UserException(BaseCode baseCode) {
        super(baseCode.getMsg());
        this.baseCode = baseCode;
    }
}
