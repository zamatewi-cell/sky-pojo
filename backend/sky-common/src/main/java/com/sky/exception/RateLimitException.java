package com.sky.exception;

/**
 * Thrown when a request exceeds a configured rate limit.
 */
public class RateLimitException extends BaseException {

    public RateLimitException(String message) {
        super(message);
    }
}
