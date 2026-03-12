package com.sky.security;

import com.sky.constant.MessageConstant;
import com.sky.exception.RateLimitException;
import com.sky.utils.RedisUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthFailureTrackerTest {

    @Mock
    private RedisUtil redisUtil;

    private AuthFailureTracker tracker;

    @BeforeEach
    void setUp() {
        tracker = new AuthFailureTracker();
        ReflectionTestUtils.setField(tracker, "redisUtil", redisUtil);
        ReflectionTestUtils.setField(tracker, "maxFailures", 3);
        ReflectionTestUtils.setField(tracker, "lockSeconds", 120L);
    }

    @Test
    void assertNotLockedShouldPassWhenLockKeyMissing() {
        when(redisUtil.get("sky:auth:lock:user:alice")).thenReturn(null);

        tracker.assertNotLocked("user", " Alice ");

        verify(redisUtil).get("sky:auth:lock:user:alice");
    }

    @Test
    void assertNotLockedShouldThrowWhenLockKeyExists() {
        when(redisUtil.get("sky:auth:lock:user:alice")).thenReturn("1");

        RateLimitException exception = Assertions.assertThrows(
                RateLimitException.class,
                () -> tracker.assertNotLocked("user", "Alice")
        );

        Assertions.assertEquals(MessageConstant.TOO_MANY_REQUESTS, exception.getMessage());
    }

    @Test
    void recordFailureShouldIncrementAndSetExpireOnFirstFailure() {
        when(redisUtil.increment("sky:auth:failure:user:alice", 1)).thenReturn(1L);

        tracker.recordFailure("user", "Alice");

        verify(redisUtil).increment("sky:auth:failure:user:alice", 1);
        verify(redisUtil).expire("sky:auth:failure:user:alice", 120L, TimeUnit.SECONDS);
        verify(redisUtil, never()).set("sky:auth:lock:user:alice", "1", 120L, TimeUnit.SECONDS);
    }

    @Test
    void recordFailureShouldLockAndClearCounterWhenThresholdReached() {
        when(redisUtil.increment("sky:auth:failure:admin:admin", 1)).thenReturn(3L);

        tracker.recordFailure("admin", "Admin");

        verify(redisUtil).set("sky:auth:lock:admin:admin", "1", 120L, TimeUnit.SECONDS);
        verify(redisUtil).delete("sky:auth:failure:admin:admin");
    }

    @Test
    void recordSuccessShouldClearFailureAndLockKeys() {
        tracker.recordSuccess("merchant", " Merchant-A ");

        verify(redisUtil).delete("sky:auth:failure:merchant:merchant-a");
        verify(redisUtil).delete("sky:auth:lock:merchant:merchant-a");
    }

    @Test
    void blankIdentifierShouldSkipRedisOperations() {
        tracker.assertNotLocked("user", " ");
        tracker.recordFailure("user", " ");
        tracker.recordSuccess("user", " ");

        verifyNoInteractions(redisUtil);
    }
}
