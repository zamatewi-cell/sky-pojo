package com.sky.interceptor;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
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
        BaseException ex = assertThrows(BaseException.class, () -> interceptor.preHandle(
                requestFor("/user/order"),
                new MockHttpServletResponse(),
                handlerMethod()
        ));

        assertEquals(MessageConstant.USER_NOT_LOGIN, ex.getMessage());
        assertNull(BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldRejectMalformedAuthorizationHeader() {
        MockHttpServletRequest request = requestFor("/user/order");
        request.addHeader("Authorization", "Token invalid");

        BaseException ex = assertThrows(BaseException.class, () -> interceptor.preHandle(
                request,
                new MockHttpServletResponse(),
                handlerMethod()
        ));

        assertEquals(MessageConstant.USER_NOT_LOGIN, ex.getMessage());
        assertNull(BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldRejectInvalidBearerToken() {
        MockHttpServletRequest request = requestFor("/user/order");
        request.addHeader("Authorization", "Bearer invalid-token");

        BaseException ex = assertThrows(BaseException.class, () -> interceptor.preHandle(
                request,
                new MockHttpServletResponse(),
                handlerMethod()
        ));

        assertEquals(MessageConstant.USER_NOT_LOGIN, ex.getMessage());
        assertNull(BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldRejectTokenWithoutUserIdClaim() {
        String token = JWT.create()
                .withClaim("username", "tester")
                .sign(Algorithm.HMAC256("jwt-token-interceptor-test-secret"));
        MockHttpServletRequest request = requestFor("/user/order");
        request.addHeader("Authorization", "Bearer " + token);

        BaseException ex = assertThrows(BaseException.class, () -> interceptor.preHandle(
                request,
                new MockHttpServletResponse(),
                handlerMethod()
        ));

        assertEquals(MessageConstant.USER_NOT_LOGIN, ex.getMessage());
        assertNull(BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldAuthorizeRoleMatchedToken() throws Exception {
        String token = JwtUtil.createToken(88L, "tester", "user");
        MockHttpServletRequest request = requestFor("/user/order");
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();
        HandlerMethod handler = handlerMethod();

        assertTrue(interceptor.preHandle(request, response, handler));
        assertEquals(88L, BaseContext.getCurrentId());

        interceptor.afterCompletion(request, response, handler, null);
        assertNull(BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldAllowRequestsWithoutProtectedPathRoleCheck() throws Exception {
        String token = JwtUtil.createToken(89L, "tester", "user");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), handlerMethod()));
        assertEquals(89L, BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldAllowRequestsForNonProtectedPath() throws Exception {
        String token = JwtUtil.createToken(91L, "tester", "user");
        MockHttpServletRequest request = requestFor("/common/download");
        request.addHeader("Authorization", "Bearer " + token);

        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), handlerMethod()));
        assertEquals(91L, BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldRejectRoleMismatch() {
        String token = JwtUtil.createToken(90L, "tester", "user");
        MockHttpServletRequest request = requestFor("/admin/order");
        request.addHeader("Authorization", "Bearer " + token);

        BaseException ex = assertThrows(BaseException.class, () -> interceptor.preHandle(
                request,
                new MockHttpServletResponse(),
                handlerMethod()
        ));

        assertEquals(MessageConstant.ACCESS_DENIED, ex.getMessage());
        assertNull(BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldInferAdminRoleFromLegacyToken() throws Exception {
        String token = JwtUtil.createToken(0L, "admin");
        MockHttpServletRequest request = requestFor("/admin/dashboard");
        request.addHeader("Authorization", "Bearer " + token);

        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), handlerMethod()));
        assertEquals(0L, BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldInferMerchantRoleFromLegacyToken() throws Exception {
        String token = JwtUtil.createToken(1001L, "merchant:1001");
        MockHttpServletRequest request = requestFor("/merchant/order");
        request.addHeader("Authorization", "Bearer " + token);

        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), handlerMethod()));
        assertEquals(1001L, BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldInferUserRoleFromLegacyTokenWithoutUsername() throws Exception {
        String token = JWT.create()
                .withClaim("userId", 1002L)
                .sign(Algorithm.HMAC256("jwt-token-interceptor-test-secret"));
        MockHttpServletRequest request = requestFor("/user/profile");
        request.addHeader("Authorization", "Bearer " + token);

        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), handlerMethod()));
        assertEquals(1002L, BaseContext.getCurrentId());
    }

    @Test
    void preHandleShouldInferUserRoleFromLegacyTokenWithoutMerchantPrefix() throws Exception {
        String token = JwtUtil.createToken(1003L, "legacy-user");
        MockHttpServletRequest request = requestFor("/user/profile");
        request.addHeader("Authorization", "Bearer " + token);

        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), handlerMethod()));
        assertEquals(1003L, BaseContext.getCurrentId());
    }

    private MockHttpServletRequest requestFor(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI(path);
        request.setServletPath(path);
        return request;
    }

    private HandlerMethod handlerMethod() throws NoSuchMethodException {
        return new HandlerMethod(new DummyController(), DummyController.class.getDeclaredMethod("secured"));
    }

    private static final class DummyController {
        public void secured() {
        }
    }
}
