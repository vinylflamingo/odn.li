package com.vinylflamingo.shorturl.redirectservice.redirect;

import jakarta.annotation.PostConstruct;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;

@Repository
public class RedisRedirectCache {
    private static final String KEY_PREFIX = "slug:";
    private final StringRedisTemplate redis;

    RedisRedirectCache(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public String getValue(String slug){
        if (redis.hasKey(KEY_PREFIX + slug)) {
            return redis.opsForValue().get(KEY_PREFIX + slug);
        }
        return null;
    }

    public void setValue(RedirectModel entity) {
        var key = KEY_PREFIX + entity.getRedirectSlug();
        redis.opsForValue().set(key, entity.getOriginalUrl().toString());
        if (entity.getExpiration() != null){
            redis.expireAt(key, entity.getExpiration().toInstant());
        }
    }
}
