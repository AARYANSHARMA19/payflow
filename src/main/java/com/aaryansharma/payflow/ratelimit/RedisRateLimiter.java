package com.aaryansharma.payflow.ratelimit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Production rate limiter using a Redis counter with a per-window TTL, so the
 * limit is enforced consistently across multiple application instances.
 */
@Component
@Profile("prod")
public class RedisRateLimiter implements RateLimiter {

    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final StringRedisTemplate redis;
    private final int limit;

    public RedisRateLimiter(StringRedisTemplate redis,
                            @Value("${app.ratelimit.requests-per-minute:60}") int limit) {
        this.redis = redis;
        this.limit = limit;
    }

    @Override
    public boolean tryAcquire(String key) {
        String redisKey = "ratelimit:" + key;
        Long count = redis.opsForValue().increment(redisKey);
        if (count != null && count == 1L) {
            redis.expire(redisKey, WINDOW);
        }
        return count != null && count <= limit;
    }
}
