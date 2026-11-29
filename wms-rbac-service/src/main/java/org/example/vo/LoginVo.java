package org.example.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import org.example.common.ApiResponse;
import org.example.common.ResponseCode;

/** 登录响应，仅公开业务码、消息和令牌。 */
@Getter
@Setter
public class LoginVo extends ApiResponse<Void> {
    private String token;

    public LoginVo(ResponseCode code, String token) {
        super(code.getCode(), code.getMsg(), null);
        this.token = token;
    }

    @Override
    @JsonIgnore
    public Void getData() {
        return super.getData();
    }
}
