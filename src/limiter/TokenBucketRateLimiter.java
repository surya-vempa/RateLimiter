package limiter;

import model.RateLimitConfig;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class TokenBucketRateLimiter extends RateLimiter {
    private final Map<String, Integer> tokens = new ConcurrentHashMap<>();
    private final Map<String, Long> lastRefillTime = new ConcurrentHashMap<>();

    public TokenBucketRateLimiter(RateLimitConfig config) {
        super(config);
    }

    @Override
    public boolean allowRequest(String userId) {
        AtomicBoolean allowed = new AtomicBoolean(false);
        long now = System.currentTimeMillis() / 1000;

        tokens.compute(userId, (key, currentTokens) -> {
            int updatedTokens = refillTokens(userId, currentTokens, now);
            if (updatedTokens > 0) {
                allowed.set(true);
                return updatedTokens - 1;
            }
            return updatedTokens;
        });

        return allowed.get();
    }

    private int refillTokens(String userId, Integer currentTokens, long now) {
        if (currentTokens == null) {
            lastRefillTime.put(userId, now);
            return config.getMaxRequests();
        }

        long lastRefill = lastRefillTime.getOrDefault(userId, now);
        long elapsedSeconds = now - lastRefill;
        int refillInterval = Math.max(1, config.getWindowInSeconds() / config.getMaxRequests());
        int tokensToAdd = (int) (elapsedSeconds / refillInterval);

        if (tokensToAdd > 0) {
            lastRefillTime.put(userId, now);
        }

        return Math.min(config.getMaxRequests(), currentTokens + tokensToAdd);
    }
}