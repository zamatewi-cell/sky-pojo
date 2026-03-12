package com.sky.interceptor;

import com.sky.constant.MessageConstant;
import com.sky.exception.RateLimitException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Clock;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rate limits public authentication endpoints to reduce brute-force abuse.
 */
@Component
@Slf4j
public class AuthRateLimitInterceptor implements HandlerInterceptor {

    private static final Set<String> LIMITED_PATHS = Set.of(
            "/user/login",
            "/user/register",
            "/admin/login",
            "/merchant/login"
    );

    private final ConcurrentMap<String, AttemptWindow> counters = new ConcurrentHashMap<>();
    private final AtomicInteger cleanupTicker = new AtomicInteger();
    private Clock clock = Clock.systemUTC();

    @Value("${sky.security.auth-rate-limit.max-attempts:10}")
    private int maxAttempts;

    @Value("${sky.security.auth-rate-limit.window-seconds:300}")
    private long windowSeconds;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = resolvePath(request);
        if (!LIMITED_PATHS.contains(path)) {
            return true;
        }

        long now = clock.millis();
        cleanupExpiredCounters(now);

        String key = path + "|" + resolveClientIp(request);
        AttemptWindow attemptWindow = counters.compute(key, (ignored, existing) -> {
            if (existing == null || existing.expiresAtMillis() <= now) {
                return new AttemptWindow(1, now + windowSeconds * 1000);
            }
            return new AttemptWindow(existing.attempts() + 1, existing.expiresAtMillis());
        });

        if (attemptWindow.attempts() > maxAttempts) {
            log.warn("Auth rate limit exceeded, path={}, clientIp={}, attempts={}, windowSeconds={}",
                    path, resolveClientIp(request), attemptWindow.attempts(), windowSeconds);
            throw new RateLimitException(MessageConstant.TOO_MANY_REQUESTS);
        }

        return true;
    }

    private void cleanupExpiredCounters(long now) {
        if ((cleanupTicker.incrementAndGet() & 0x3F) != 0) {
            return;
        }
        counters.entrySet().removeIf(entry -> entry.getValue().expiresAtMillis() <= now);
    }

    private String resolvePath(HttpServletRequest request) {
        String servletPath = request.getServletPath();
        if (StringUtils.hasText(servletPath)) {
            return servletPath;
        }
        return request.getRequestURI();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr();
        return StringUtils.hasText(remoteAddr) ? remoteAddr : "unknown";
    }

    private record AttemptWindow(int attempts, long expiresAtMillis) {
    }
}
