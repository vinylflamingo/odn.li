package com.vinylflamingo.shorturl.manageservice.redirect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedisRedirectCounterTest {

    @Mock
    StringRedisTemplate redis;

    @Mock
    ValueOperations<String, String> valueOps;

    @Mock
    RedirectRepository repo;

    @Test
    void seedInitializesCounterToRowCount() {
        when(redis.opsForValue()).thenReturn(valueOps);
        when(repo.getCount()).thenReturn(5);

        new RedisRedirectCounter(redis, repo).seed();

        verify(valueOps).setIfAbsent("url:counter", "5");
    }

    @Test
    void nextReturnsIncrementedValue() {
        when(redis.opsForValue()).thenReturn(valueOps);
        when(valueOps.increment("url:counter")).thenReturn(916_132_840L);

        assertThat(new RedisRedirectCounter(redis, repo).next()).isEqualTo(916_132_840L);
    }

    @Test
    void nextThrowsWhenRedisReturnsNull() {
        when(redis.opsForValue()).thenReturn(valueOps);
        when(valueOps.increment("url:counter")).thenReturn(null);

        assertThatThrownBy(() -> new RedisRedirectCounter(redis, repo).next())
                .isInstanceOf(IllegalStateException.class);
    }
}
