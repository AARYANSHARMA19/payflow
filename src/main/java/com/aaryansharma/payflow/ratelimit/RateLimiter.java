package com.aaryansharma.payflow.ratelimit;

/**
 * Abstraction over rate limiting. In-memory by default, Redis-backed under the
 * {@code prod} profile so limits are shared across instances.
 */
public interface RateLimiter {

    /**
     * @return {@code true} if the request is allowed, {@code false} if the
     * caller has exceeded their quota for the current window.
     */
    boolean tryAcquire(String key);
}
