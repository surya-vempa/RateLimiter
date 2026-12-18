import enums.UserTier;
import model.User;
import service.RateLimiterService;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        RateLimiterService rateLimiterService = new RateLimiterService();

        User freeUser = new User("user_free_1", UserTier.FREE);
        User premiumUser = new User("user_premium_1", UserTier.PREMIUM);

        // 1. Sequential test
        System.out.println("=== FREE USER (15 requests, limit 10/60s) ===");
        for (int i = 1; i <= 15; i++) {
            boolean allowed = rateLimiterService.allowRequest(freeUser);
            System.out.println("Request " + i + ": " + (allowed ? "ALLOWED" : "BLOCKED (429)"));
        }

        System.out.println("\n=== PREMIUM USER (120 requests, limit 100/60s) ===");
        int premiumAllowed = 0;
        for (int i = 1; i <= 120; i++) {
            boolean allowed = rateLimiterService.allowRequest(premiumUser);
            if (allowed) {
                premiumAllowed++;
            }
            System.out.println("Request " + i + ": " + (allowed ? "ALLOWED" : "BLOCKED (429)"));
        }
        System.out.println("Premium allowed total: " + premiumAllowed);

        // 2. Thread-safety test (20 simultaneous requests for a fresh FREE user)
        System.out.println("\n=== CONCURRENCY TEST (20 simultaneous requests, limit 10/60s) ===");
        User concurrentUser = new User("user_free_concurrent", UserTier.FREE);
        testConcurrency(rateLimiterService, concurrentUser, 20);
    }

    private static void testConcurrency(RateLimiterService service, User user, int totalRequests)
            throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(totalRequests);
        CountDownLatch latch = new CountDownLatch(totalRequests);
        AtomicInteger allowedCount = new AtomicInteger(0);

        for (int i = 1; i <= totalRequests; i++) {
            final int reqId = i;
            executor.submit(() -> {
                try {
                    boolean allowed = service.allowRequest(user);
                    if (allowed) {
                        allowedCount.incrementAndGet();
                    }
                    System.out.println("Concurrent Request " + reqId + ": " + (allowed ? "ALLOWED" : "BLOCKED (429)"));
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();
        System.out.println("Total allowed out of " + totalRequests + ": " + allowedCount.get());
    }
}