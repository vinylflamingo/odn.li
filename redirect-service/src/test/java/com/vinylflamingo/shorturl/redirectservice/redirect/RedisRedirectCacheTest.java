package com.vinylflamingo.shorturl.redirectservice.redirect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.net.URI;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedisRedirectCacheTest {

    @Mock
    StringRedisTemplate redis;

    @Mock
    ValueOperations<String, String> valueOps;

    RedirectModel entry(OffsetDateTime expiration) {
        var entity = new RedirectModel();
        entity.setRedirectSlug("abc123");
        entity.setOriginalUrl(URI.create("https://example.com"));
        entity.setExpiration(expiration);
        return entity;
    }

    @Test
    void getValueReturnsCachedValue() {
        when(redis.hasKey("slug:abc123")).thenReturn(true);
        when(redis.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("slug:abc123")).thenReturn("https://example.com");

        assertThat(new RedisRedirectCache(redis).getValue("abc123")).isEqualTo("https://example.com");
    }

    @Test
    void getValueReturnsNullWhenKeyIsAbsent() {
        when(redis.hasKey("slug:missing")).thenReturn(false);

        assertThat(new RedisRedirectCache(redis).getValue("missing")).isNull();
    }

    @Test
    void setValueStoresWithoutTtlWhenNoExpiration() {
        when(redis.opsForValue()).thenReturn(valueOps);

        new RedisRedirectCache(redis).setValue(entry(null));

        verify(valueOps).set("slug:abc123", "https://example.com");
    }

    @Test
    void setValueExpiresKeyAtExpirationTime() {
        when(redis.opsForValue()).thenReturn(valueOps);
        var expiration = OffsetDateTime.now().plus(1, ChronoUnit.HOURS);

        new RedisRedirectCache(redis).setValue(entry(expiration));

        verify(valueOps).set("slug:abc123", "https://example.com");
        verify(redis).expireAt("slug:abc123", expiration.toInstant());
    }
}
