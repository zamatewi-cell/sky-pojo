package com.sky.interceptor;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.exception.BaseException;
import com.sky.utils.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenInterceptorTest {

    private final JwtTokenInterceptor interceptor = new JwtTokenInterceptor();

    @BeforeEach
    void setUp() {
        JwtUtil.configure("jwt-token-interceptor-test-secret", 86400000L);
        BaseContext.removeCurrentId();
    }

    @AfterEach
    void tearDown() {
        BaseContext.removeCurrentId();
    }

    @Test
    void preHandleShouldSkipNonHandlerMethod() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertTrue(interceptor.preHandle(request, response, new Object()));
        assertNull(BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldRejectMissingAuthorizationHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        BaseException ex = assertThrows(
                BaseException.class,
                () -> interceptor.preHandle(request, response, handlerMethod())
        );

        assertEquals(MessageConstant.USER_NOT_LOGIN, ex.getMessage());
        assertNull(BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldRejectAuthorizationHeaderWithoutBearerPrefix() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Token abc");
        MockHttpServletResponse response = new MockHttpServletResponse();

        BaseException ex = assertThrows(
                BaseException.class,
                () -> interceptor.preHandle(request, response, handlerMethod())
        );

        assertEquals(MessageConstant.USER_NOT_LOGIN, ex.getMessage());
        assertNull(BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldRejectInvalidBearerToken() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();

        BaseException ex = assertThrows(
                BaseException.class,
                () -> interceptor.preHandle(request, response, handlerMethod())
        );

        assertEquals(MessageConstant.USER_NOT_LOGIN, ex.getMessage());
        assertNull(BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldSetCurrentIdForValidTokenAndClearItAfterCompletion() throws Exception {
        String token = JwtUtil.createToken(88L, "tester");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();
        HandlerMethod handler = handlerMethod();

        assertTrue(interceptor.preHandle(request, response, handler));
        assertEquals(88L, BaseContext.getCurrentId());

        interceptor.afterCompletion(request, response, handler, null);
        assertNull(BaseContext.getCurrentId());
    }

    private HandlerMethod handlerMethod() throws NoSuchMethodException {
        return new HandlerMethod(new DummyController(), DummyController.class.getDeclaredMethod("secured"));
    }

    private static final class DummyController {
        public void secured() {
        }
    }
}
