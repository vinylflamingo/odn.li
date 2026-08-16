package com.vinylflamingo.shorturl.manageservice.redirect;

import jakarta.annotation.PostConstruct;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RedisRedirectCounter {
    private static final String KEY = "url:counter";
    private final StringRedisTemplate redis;
    private final RedirectRepository repo;

    RedisRedirectCounter(StringRedisTemplate redis, RedirectRepository repo) {
        this.redis = redis;
        this.repo = repo;
    }

    public long next(){
        var count = redis.opsForValue().increment(KEY);
        if (count == null) throw new IllegalStateException("Redis INCR Returned null");
        return count;
    }

    /// Post Construct runs ONCE on spring startup.
    /// When spring instantiates this class, after
    /// construction, it will run seed() which checks
    /// if the cache has the key already.
    /// If it's a fresh cache we use the amount of rows in
    /// the table + COUNT_FLOOR to get a fresh count to start on.
    @PostConstruct
    public void seed() {
        redis.opsForValue().setIfAbsent(KEY, repo.getCount().toString());
    }
}
