package com.sky.handler;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.exception.RateLimitException;
import com.sky.result.Result;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.core.MethodParameter;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void exceptionHandlerShouldMapUserNotLoginTo401() {
        Result<String> result = handler.exceptionHandler(new BaseException(MessageConstant.USER_NOT_LOGIN));

        assertEquals(401, result.getCode());
        assertEquals(MessageConstant.USER_NOT_LOGIN, result.getMessage());
    }

    @Test
    void exceptionHandlerShouldKeepBusinessExceptionsAt500() {
        Result<String> result = handler.exceptionHandler(new BaseException("business failed"));

        assertEquals(500, result.getCode());
        assertEquals("business failed", result.getMessage());
    }

    @Test
    void exceptionHandlerShouldMapRateLimitExceptionTo429() {
        ResponseEntity<Result<String>> response = handler.exceptionHandler(
                new RateLimitException(MessageConstant.TOO_MANY_REQUESTS)
        );

        assertEquals(429, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(429, response.getBody().getCode());
        assertEquals(MessageConstant.TOO_MANY_REQUESTS, response.getBody().getMessage());
    }

    @Test
    void exceptionHandlerShouldConvertDuplicateSqlErrorToAlreadyExistsMessage() {
        Result<String> result = handler.exceptionHandler(
                new SQLIntegrityConstraintViolationException("Duplicate entry 'alice' for key 'idx_username'")
        );

        assertEquals(500, result.getCode());
        assertEquals("'alice'" + MessageConstant.ALREADY_EXISTS, result.getMessage());
    }

    @Test
    void exceptionHandlerShouldFallbackUsernameWhenDuplicateSqlErrorHasShortMessage() {
        Result<String> result = handler.exceptionHandler(
                new SQLIntegrityConstraintViolationException("Duplicate entry")
        );

        assertEquals(500, result.getCode());
        assertEquals("记录" + MessageConstant.ALREADY_EXISTS, result.getMessage());
    }

    @Test
    void exceptionHandlerShouldFallbackUnknownSqlErrorMessageWhenSqlMessageIsNull() {
        Result<String> result = handler.exceptionHandler(
                new SQLIntegrityConstraintViolationException((String) null)
        );

        assertEquals(500, result.getCode());
        assertEquals(MessageConstant.UNKNOWN_ERROR, result.getMessage());
    }

    @Test
    void exceptionHandlerShouldFallbackUnknownSqlErrorMessage() {
        Result<String> result = handler.exceptionHandler(
                new SQLIntegrityConstraintViolationException("constraint failed")
        );

        assertEquals(500, result.getCode());
        assertEquals(MessageConstant.UNKNOWN_ERROR, result.getMessage());
    }

    @Test
    void exceptionHandlerShouldWrapUnexpectedExceptions() {
        Result<String> result = handler.exceptionHandler(new Exception("boom"));

        assertEquals(500, result.getCode());
        assertNotNull(result.getMessage());
    }

    @Test
    void exceptionHandlerShouldReturnBadRequestEntityForMissingParameter() {
        ResponseEntity<Result<String>> response = handler.exceptionHandler(
                new org.springframework.web.bind.MissingServletRequestParameterException("merchantId", "Long")
        );

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
    }

    @Test
    void exceptionHandlerShouldReturnBadRequestEntityForBindException() {
        BindException bindException = new BindException(new Object(), "target");
        bindException.addError(new FieldError("target", "phone", "bad phone"));

        ResponseEntity<Result<String>> response = handler.exceptionHandler(bindException);

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
        assertEquals("bad phone", response.getBody().getMessage());
    }

    @Test
    void exceptionHandlerShouldFallbackBadRequestMessageForBindExceptionWithoutFieldErrorMessage() {
        BindException bindException = new BindException(new Object(), "target");
        bindException.addError(new FieldError("target", "phone", null, false, null, null, " "));

        ResponseEntity<Result<String>> response = handler.exceptionHandler(bindException);

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
        assertNotNull(response.getBody().getMessage());
    }

    @Test
    void exceptionHandlerShouldFallbackBadRequestMessageForBindExceptionWithoutFieldError() {
        BindException bindException = new BindException(new Object(), "target");

        ResponseEntity<Result<String>> response = handler.exceptionHandler(bindException);

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
        assertNotNull(response.getBody().getMessage());
    }

    @Test
    void exceptionHandlerShouldFallbackBadRequestMessageForMethodArgumentNotValidWithoutFieldErrorMessage() throws NoSuchMethodException {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new DummyRequest(), "dummyRequest");
        bindingResult.addError(new FieldError("dummyRequest", "name", null, false, null, null, null));
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(dummyMethodParameter(), bindingResult);

        ResponseEntity<Result<String>> response = handler.exceptionHandler(exception);

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
        assertNotNull(response.getBody().getMessage());
    }

    @Test
    void exceptionHandlerShouldReturnBadRequestEntityForMethodArgumentNotValidException() throws NoSuchMethodException {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new DummyRequest(), "dummyRequest");
        bindingResult.addError(new FieldError("dummyRequest", "name", "bad request body"));
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(dummyMethodParameter(), bindingResult);

        ResponseEntity<Result<String>> response = handler.exceptionHandler(exception);

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
        assertEquals("bad request body", response.getBody().getMessage());
    }

    @Test
    void exceptionHandlerShouldReturnBadRequestEntityForConstraintViolationException() {
        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        when(violation.getMessage()).thenReturn("invalid query");

        ResponseEntity<Result<String>> response = handler.exceptionHandler(
                new ConstraintViolationException(Set.of(violation))
        );

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
        assertEquals("invalid query", response.getBody().getMessage());
    }

    @Test
    void exceptionHandlerShouldFallbackBadRequestMessageForEmptyConstraintViolations() {
        ResponseEntity<Result<String>> response = handler.exceptionHandler(
                new ConstraintViolationException(Collections.emptySet())
        );

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
        assertNotNull(response.getBody().getMessage());
    }

    @Test
    void exceptionHandlerShouldReturnBadRequestEntityForTypeMismatch() {
        ResponseEntity<Result<String>> response = handler.exceptionHandler(
                new MethodArgumentTypeMismatchException("abc", Long.class, "orderId", null, new IllegalArgumentException("bad type"))
        );

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
        assertEquals("orderId格式不正确", response.getBody().getMessage());
    }

    @Test
    void exceptionHandlerShouldReturnBadRequestEntityForUnreadableMessage() {
        ResponseEntity<Result<String>> response = handler.exceptionHandler(
                new HttpMessageNotReadableException("bad body", new MockHttpInputMessage(new byte[0]))
        );

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
        assertNotNull(response.getBody().getMessage());
    }

    private MethodParameter dummyMethodParameter() throws NoSuchMethodException {
        return new MethodParameter(DummyController.class.getDeclaredMethod("submit", DummyRequest.class), 0);
    }

    private static final class DummyController {
        @SuppressWarnings("unused")
        public void submit(DummyRequest request) {
        }
    }

    private static final class DummyRequest {
    }
}
