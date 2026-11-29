package org.example.exception;

import org.example.common.ApiResponse;
import org.example.enums.BaseCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex) {
        BaseCode baseCode = ex.getBaseCode();
        return ResponseEntity.status(resolveStatus(baseCode.getCode()))
                .body(ApiResponse.error(baseCode.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(BaseCode.INVALID_ARGUMENT.getCode(), "参数格式无效：" + ex.getName()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidFields(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(BaseCode.INVALID_ARGUMENT));
    }

    @ExceptionHandler(org.springframework.dao.DuplicateKeyException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateKey() {
        return ResponseEntity.badRequest().body(ApiResponse.error(BaseCode.SUPPLIER_CODE_EXISTS));
    }

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleUploadTooLarge() {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(ApiResponse.error(BaseCode.FILE_TOO_LARGE));
    }

    @ExceptionHandler(org.springframework.web.multipart.support.MissingServletRequestPartException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingFile() {
        return ResponseEntity.badRequest().body(ApiResponse.error(BaseCode.INVALID_ARGUMENT.getCode(), "请选择Excel文件，上传字段名为file"));
    }

    /**
     * 业务码约定：前三位为 HTTP 状态码（40001 -> 400，40401 -> 404），
     * 非 4xx/5xx 或无法解析时回退为 500。
     */
    private HttpStatus resolveStatus(int code) {
        int status = code / 100;
        if (status >= 400 && status < 600) {
            HttpStatus resolved = HttpStatus.resolve(status);
            if (resolved != null) {
                return resolved;
            }
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
