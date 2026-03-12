package com.sky.interceptor;

import com.sky.constant.MessageConstant;
import com.sky.exception.RateLimitException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.method.HandlerMethod;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

class AuthRateLimitInterceptorTest {

    @Test
    void preHandleShouldIgnoreNonLimitedPaths() throws Exception {
        AuthRateLimitInterceptor interceptor = newInterceptor(1, 300, Instant.parse("2026-03-11T12:00:00Z"));
        MockHttpServletRequest request = request("POST", "/user/order/submit", "127.0.0.1");

        boolean allowed = interceptor.preHandle(request, new MockHttpServletResponse(), handlerMethod("submit"));

        Assertions.assertTrue(allowed);
    }

    @Test
    void preHandleShouldAllowRequestsWithinThreshold() throws Exception {
        AuthRateLimitInterceptor interceptor = newInterceptor(2, 300, Instant.parse("2026-03-11T12:00:00Z"));

        boolean firstAllowed = interceptor.preHandle(
                request("POST", "/user/login", "127.0.0.1"),
                new MockHttpServletResponse(),
                handlerMethod("submit")
        );
        boolean secondAllowed = interceptor.preHandle(
                request("POST", "/user/login", "127.0.0.1"),
                new MockHttpServletResponse(),
                handlerMethod("submit")
        );

        Assertions.assertTrue(firstAllowed);
        Assertions.assertTrue(secondAllowed);
    }

    @Test
    void preHandleShouldRejectRequestsExceedingThreshold() throws Exception {
        AuthRateLimitInterceptor interceptor = newInterceptor(2, 300, Instant.parse("2026-03-11T12:00:00Z"));

        interceptor.preHandle(request("POST", "/user/login", "127.0.0.1"), new MockHttpServletResponse(), handlerMethod("submit"));
        interceptor.preHandle(request("POST", "/user/login", "127.0.0.1"), new MockHttpServletResponse(), handlerMethod("submit"));

        RateLimitException exception = Assertions.assertThrows(
                RateLimitException.class,
                () -> interceptor.preHandle(
                        request("POST", "/user/login", "127.0.0.1"),
                        new MockHttpServletResponse(),
                        handlerMethod("submit")
                )
        );

        Assertions.assertEquals(MessageConstant.TOO_MANY_REQUESTS, exception.getMessage());
    }

    @Test
    void preHandleShouldTrackDifferentPathsSeparately() throws Exception {
        AuthRateLimitInterceptor interceptor = newInterceptor(1, 300, Instant.parse("2026-03-11T12:00:00Z"));

        boolean loginAllowed = interceptor.preHandle(
                request("POST", "/user/login", "127.0.0.1"),
                new MockHttpServletResponse(),
                handlerMethod("submit")
        );
        boolean registerAllowed = interceptor.preHandle(
                request("POST", "/user/register", "127.0.0.1"),
                new MockHttpServletResponse(),
                handlerMethod("submit")
        );

        Assertions.assertTrue(loginAllowed);
        Assertions.assertTrue(registerAllowed);
    }

    @Test
    void preHandleShouldResetAfterWindowExpires() throws Exception {
        MutableClock clock = new MutableClock(Instant.parse("2026-03-11T12:00:00Z"));
        AuthRateLimitInterceptor interceptor = newInterceptor(1, 60, clock);

        interceptor.preHandle(request("POST", "/admin/login", "127.0.0.1"), new MockHttpServletResponse(), handlerMethod("submit"));
        Assertions.assertThrows(
                RateLimitException.class,
                () -> interceptor.preHandle(
                        request("POST", "/admin/login", "127.0.0.1"),
                        new MockHttpServletResponse(),
                        handlerMethod("submit")
                )
        );

        clock.setInstant(clock.instant().plusSeconds(61));

        boolean allowedAfterReset = interceptor.preHandle(
                request("POST", "/admin/login", "127.0.0.1"),
                new MockHttpServletResponse(),
                handlerMethod("submit")
        );

        Assertions.assertTrue(allowedAfterReset);
    }

    private AuthRateLimitInterceptor newInterceptor(int maxAttempts, long windowSeconds, Instant now) {
        return newInterceptor(maxAttempts, windowSeconds, Clock.fixed(now, ZoneId.of("UTC")));
    }

    private AuthRateLimitInterceptor newInterceptor(int maxAttempts, long windowSeconds, Clock clock) {
        AuthRateLimitInterceptor interceptor = new AuthRateLimitInterceptor();
        ReflectionTestUtils.setField(interceptor, "maxAttempts", maxAttempts);
        ReflectionTestUtils.setField(interceptor, "windowSeconds", windowSeconds);
        ReflectionTestUtils.setField(interceptor, "clock", clock);
        return interceptor;
    }

    private MockHttpServletRequest request(String method, String path, String remoteAddr) {
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        request.setRemoteAddr(remoteAddr);
        request.setServletPath(path);
        return request;
    }

    private HandlerMethod handlerMethod(String methodName) throws NoSuchMethodException {
        return new HandlerMethod(new DummyController(), DummyController.class.getDeclaredMethod(methodName));
    }

    private static final class DummyController {
        @SuppressWarnings("unused")
        public void submit() {
        }
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }

        private void setInstant(Instant instant) {
            this.instant = instant;
        }
    }
}
