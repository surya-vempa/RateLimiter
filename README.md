# Rate Limiter (LLD in Java)

A thread-safe, extensible Low-Level Design (LLD) implementation of a **Rate Limiter** in Java, based on the walkthrough in *Design Rate Limiter (LLD) - Token Bucket, Fixed & Sliding Window with Thread Safety* (Shubh Patel).

It limits requests by **user ID** and **subscription tier** (`FREE` vs. `PREMIUM`), using the **Factory** and **Strategy/Template** patterns and per-user synchronization via `ConcurrentHashMap.compute()`.

---

## Architecture & Request Flow Diagram

```text
                        +--------------------+
                        |       Client       |
                        +---------+----------+
                                  |
                                  | allowRequest(User)
                                  v
                        +--------------------+
                        | RateLimiterService |
                        |  (EnumMap<Tier,    |
                        |    RateLimiter>)    |
                        +----+----------+----+
                             |          |
               UserTier.FREE |          | UserTier.PREMIUM
            (Token Bucket,   |          | (Fixed Window,
             10 req / 60s)   |          |  100 req / 60s)
                             v          v
       +---------------------------------------------------+
       |               RateLimiterFactory                  |
       +---+------------------------+------------------+---+
           |                        |                  |
           v                        v                  v
+---------------------+  +---------------------+  +------------------------+
| TokenBucket         |  | FixedWindow         |  | SlidingWindowLog       |
| RateLimiter         |  | RateLimiter         |  | RateLimiter            |
+----------+----------+  +----------+----------+  +-----------+------------+
           |                        |                     |
           +------------------------+---------------------+
                                    |
                                    v
                     +------------------------------+
                     | allowRequest(userId) -> bool |
                     |  true  : forward to server   |
                     |  false : return HTTP 429     |
                     +------------------------------+

 <img width="2816" height="1536" alt="image" src="https://github.com/user-attachments/assets/85fd5614-b8b5-47eb-bd0f-e6ea2575f61a" />
