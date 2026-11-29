package org.example.exception;

import org.example.common.ApiResponse;
import org.example.enums.BaseCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
  public ResponseEntity<ApiResponse<Void>> handleDenied(Exception exception) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error(BaseCode.FORBIDDEN));
  }

  @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
  public ResponseEntity<ApiResponse<Void>> handleConflict(Exception exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(ApiResponse.error(BaseCode.DUPLICATE_RESOURCE));
  }

  @ExceptionHandler(UserException.class)
  public ResponseEntity<ApiResponse<Void>> handleUserException(UserException exception) {
    BaseCode code = exception.getBaseCode();
    HttpStatus status =
        switch (code) {
          case USER_NOT_FOUND, RESOURCE_NOT_FOUND -> HttpStatus.NOT_FOUND;
          case INVALID_CREDENTIALS -> HttpStatus.UNAUTHORIZED;
          case USER_DISABLED, FORBIDDEN, ADMIN_PROTECTED, SYSTEM_MENU_PROTECTED ->
              HttpStatus.FORBIDDEN;
          case DUPLICATE_RESOURCE, MENU_HAS_CHILDREN -> HttpStatus.CONFLICT;
          default -> HttpStatus.BAD_REQUEST;
        };
    return ResponseEntity.status(status).body(ApiResponse.error(code));
  }

  @ExceptionHandler({
    MethodArgumentTypeMismatchException.class,
    HttpMessageNotReadableException.class,
    MissingServletRequestParameterException.class
  })
  public ResponseEntity<ApiResponse<Void>> handleInvalidArgument(Exception exception) {
    return ResponseEntity.badRequest().body(ApiResponse.error(BaseCode.INVALID_ARGUMENT));
  }
}
