package org.example.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(title = "ApiResponse", description = "数据响应规范结构")
public class ApiResponse<T> implements Serializable {

    @Schema(description = "业务响应码")
    private Integer code;

    @Schema(description = "提示信息")
    private String message;

    @Schema(description = "响应的具体数据")
    private T data;

    public ApiResponse(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResponse<T> ok(ResponseCode code, T data) {
        return ok(code.getCode(), code.getMsg(), data);
    }

    public static <T> ApiResponse<T> ok(Integer code, String message, T data) {
        return new ApiResponse<>(code, message, data);
    }

    public static <T> ApiResponse<T> error(Integer code, String message, T data) {
        return new ApiResponse<>(code, message, data);
    }

    public static <T> ApiResponse<T> error(Integer code, String message) {
        return error(code, message, null);
    }

    public static <T> ApiResponse<T> error(Integer code, T data) {
        return error(code, null, data);
    }

    public static <T> ApiResponse<T> error(ResponseCode code, T data) {
        return error(code.getCode(), code.getMsg(), data);
    }

    public static <T> ApiResponse<T> error(ResponseCode code) {
        return error(code, null);
    }

    public static <T> ApiResponse<T> error(String message) {
        return error(-100, message);
    }

    public static <T> ApiResponse<T> error() {
        return error("系统错误，请稍后重试!");
    }
}
