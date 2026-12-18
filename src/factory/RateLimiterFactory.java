package factory;

import enums.RateLimiterType;
import limiter.FixedWindowRateLimiter;
import limiter.RateLimiter;
import limiter.SlidingWindowLogRateLimiter;
import limiter.TokenBucketRateLimiter;
import model.RateLimitConfig;

public class RateLimiterFactory {
    public static RateLimiter createRateLimiter(RateLimiterType type, RateLimitConfig config) {
        switch (type) {
            case TOKEN_BUCKET:
                return new TokenBucketRateLimiter(config);
            case FIXED_WINDOW:
                return new FixedWindowRateLimiter(config);
            case SLIDING_WINDOW_LOG:
                return new SlidingWindowLogRateLimiter(config);
            default:
                throw new IllegalArgumentException("Unsupported rate limiter type: " + type);
        }
    }
}