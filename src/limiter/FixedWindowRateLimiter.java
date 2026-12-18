package limiter;

import model.RateLimitConfig;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class FixedWindowRateLimiter extends RateLimiter {
    private final Map<String, Integer> requestCounts = new ConcurrentHashMap<>();
    private final Map<String, Long> lastWindowStart = new ConcurrentHashMap<>();

    public FixedWindowRateLimiter(RateLimitConfig config) {
        super(config);
    }

    @Override
    public boolean allowRequest(String userId) {
        AtomicBoolean allowed = new AtomicBoolean(false);
        long currentWindow = (System.currentTimeMillis() / 1000) / config.getWindowInSeconds();

        requestCounts.compute(userId, (key, count) -> {
            long lastWindow = lastWindowStart.getOrDefault(userId, -1L);

            if (lastWindow != currentWindow) {
                lastWindowStart.put(userId, currentWindow);
                allowed.set(true);
                return 1;
            }

            if (count != null && count < config.getMaxRequests()) {
                allowed.set(true);
                return count + 1;
            }

            return count == null ? 0 : count;
        });

        return allowed.get();
    }
}