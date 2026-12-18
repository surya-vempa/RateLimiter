package limiter;

import model.RateLimitConfig;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class SlidingWindowLogRateLimiter extends RateLimiter {
    private final Map<String, Deque<Long>> requestLogs = new ConcurrentHashMap<>();

    public SlidingWindowLogRateLimiter(RateLimitConfig config) {
        super(config);
    }

    @Override
    public boolean allowRequest(String userId) {
        AtomicBoolean allowed = new AtomicBoolean(false);
        long now = System.currentTimeMillis() / 1000;

        requestLogs.compute(userId, (key, timestamps) -> {
            if (timestamps == null) {
                timestamps = new ArrayDeque<>();
            }

            while (!timestamps.isEmpty() && (now - timestamps.peekFirst()) >= config.getWindowInSeconds()) {
                timestamps.pollFirst();
            }

            if (timestamps.size() < config.getMaxRequests()) {
                timestamps.addLast(now);
                allowed.set(true);
            }

            return timestamps;
        });

        return allowed.get();
    }
}