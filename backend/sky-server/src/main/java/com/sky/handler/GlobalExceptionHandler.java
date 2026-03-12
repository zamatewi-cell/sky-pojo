package com.sky.handler;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.exception.RateLimitException;
import com.sky.result.Result;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Global exception handling.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final int BAD_REQUEST_CODE = 400;
    private static final String BAD_REQUEST_MESSAGE = "请求参数不合法";

    /**
     * Handle business exceptions.
     */
    @ExceptionHandler(BaseException.class)
    public Result<String> exceptionHandler(BaseException ex) {
        log.error("业务异常: {}", ex.getMessage());
        if (MessageConstant.USER_NOT_LOGIN.equals(ex.getMessage())) {
            return Result.error(401, ex.getMessage());
        }
        return Result.error(ex.getMessage());
    }

    /**
     * Handle rate limit violations.
     */
    @ExceptionHandler(RateLimitException.class)
    public ResponseEntity<Result<String>> exceptionHandler(RateLimitException ex) {
        log.warn("请求触发限流: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Result.error(HttpStatus.TOO_MANY_REQUESTS.value(), ex.getMessage()));
    }

    /**
     * Handle SQL constraint violations.
     */
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public Result<String> exceptionHandler(SQLIntegrityConstraintViolationException ex) {
        log.error("SQL异常: {}", ex.getMessage());
        String message = ex.getMessage();
        if (message != null && message.contains("Duplicate entry")) {
            String[] split = message.split(" ");
            String username = split.length > 2 ? split[2] : "记录";
            return Result.error(username + "已存在");
        }
        return Result.error("未知错误");
    }

    /**
     * Handle request-body validation failures.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<String>> exceptionHandler(MethodArgumentNotValidException ex) {
        log.warn("请求体参数校验失败: {}", ex.getMessage());
        return badRequest(resolveFieldErrorMessage(ex.getBindingResult().getFieldError()));
    }

    /**
     * Handle binding validation failures.
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<String>> exceptionHandler(BindException ex) {
        log.warn("请求参数绑定失败: {}", ex.getMessage());
        return badRequest(resolveFieldErrorMessage(ex.getBindingResult().getFieldError()));
    }

    /**
     * Handle method-parameter validation failures.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<String>> exceptionHandler(ConstraintViolationException ex) {
        log.warn("请求参数约束校验失败: {}", ex.getMessage());
        String message = ex.getConstraintViolations().stream()
                .findFirst()
                .map(violation -> violation.getMessage())
                .orElse(BAD_REQUEST_MESSAGE);
        return badRequest(message);
    }

    /**
     * Handle missing required parameters.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Result<String>> exceptionHandler(MissingServletRequestParameterException ex) {
        log.warn("缺少请求参数: {}", ex.getMessage());
        return badRequest(ex.getParameterName() + "不能为空");
    }

    /**
     * Handle request-parameter type mismatches.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Result<String>> exceptionHandler(MethodArgumentTypeMismatchException ex) {
        log.warn("请求参数类型不匹配: {}", ex.getMessage());
        return badRequest(ex.getName() + "格式不正确");
    }

    /**
     * Handle unreadable request bodies.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<String>> exceptionHandler(HttpMessageNotReadableException ex) {
        log.warn("请求体解析失败: {}", ex.getMessage());
        return badRequest("请求体格式错误");
    }

    /**
     * Handle all uncaught exceptions.
     */
    @ExceptionHandler(Exception.class)
    public Result<String> exceptionHandler(Exception ex) {
        log.error("系统异常: {}", ex.getMessage(), ex);
        return Result.error("系统异常，请联系管理员");
    }

    private ResponseEntity<Result<String>> badRequest(String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.error(BAD_REQUEST_CODE, message));
    }

    private String resolveFieldErrorMessage(FieldError fieldError) {
        if (fieldError == null || fieldError.getDefaultMessage() == null || fieldError.getDefaultMessage().isBlank()) {
            return BAD_REQUEST_MESSAGE;
        }
        return fieldError.getDefaultMessage();
    }
}
