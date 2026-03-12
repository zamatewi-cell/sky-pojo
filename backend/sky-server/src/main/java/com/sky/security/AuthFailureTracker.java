package com.sky.security;

import com.sky.constant.MessageConstant;
import com.sky.constant.RedisConstant;
import com.sky.exception.RateLimitException;
import com.sky.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Tracks repeated authentication failures and applies short lockouts.
 */
@Component
@Slf4j
public class AuthFailureTracker {

    @Autowired
    private RedisUtil redisUtil;

    @Value("${sky.security.auth-lock.max-failures:5}")
    private int maxFailures;

    @Value("${sky.security.auth-lock.lock-seconds:900}")
    private long lockSeconds;

    public void assertNotLocked(String scope, String identifier) {
        String normalizedIdentifier = normalizeIdentifier(identifier);
        if (!StringUtils.hasText(normalizedIdentifier)) {
            return;
        }

        if (redisUtil.get(buildLockKey(scope, normalizedIdentifier)) != null) {
            log.warn("Authentication locked, scope={}, identifier={}", scope, normalizedIdentifier);
            throw new RateLimitException(MessageConstant.TOO_MANY_REQUESTS);
        }
    }

    public void recordFailure(String scope, String identifier) {
        String normalizedIdentifier = normalizeIdentifier(identifier);
        if (!StringUtils.hasText(normalizedIdentifier)) {
            return;
        }

        String failureKey = buildFailureKey(scope, normalizedIdentifier);
        Long failures = redisUtil.increment(failureKey, 1);
        if (failures == null || failures <= 0) {
            return;
        }

        if (failures == 1L) {
            redisUtil.expire(failureKey, lockSeconds, TimeUnit.SECONDS);
        }

        if (failures >= maxFailures) {
            String lockKey = buildLockKey(scope, normalizedIdentifier);
            redisUtil.set(lockKey, "1", lockSeconds, TimeUnit.SECONDS);
            redisUtil.delete(failureKey);
            log.warn("Authentication locked after repeated failures, scope={}, identifier={}, failures={}",
                    scope, normalizedIdentifier, failures);
        }
    }

    public void recordSuccess(String scope, String identifier) {
        String normalizedIdentifier = normalizeIdentifier(identifier);
        if (!StringUtils.hasText(normalizedIdentifier)) {
            return;
        }

        redisUtil.delete(buildFailureKey(scope, normalizedIdentifier));
        redisUtil.delete(buildLockKey(scope, normalizedIdentifier));
    }

    private String buildFailureKey(String scope, String normalizedIdentifier) {
        return RedisConstant.AUTH_FAILURE_CACHE_KEY + normalizeScope(scope) + ":" + normalizedIdentifier;
    }

    private String buildLockKey(String scope, String normalizedIdentifier) {
        return RedisConstant.AUTH_LOCK_CACHE_KEY + normalizeScope(scope) + ":" + normalizedIdentifier;
    }

    private String normalizeIdentifier(String identifier) {
        if (!StringUtils.hasText(identifier)) {
            return "";
        }
        return identifier.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeScope(String scope) {
        if (!StringUtils.hasText(scope)) {
            return "unknown";
        }
        return scope.trim().toLowerCase(Locale.ROOT);
    }
}
