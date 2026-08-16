package com.vinylflamingo.shorturl.redirectservice.redirect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedirectServiceTest {

    @Mock
    RedirectRepository repository;

    @Mock
    RedisRedirectCache cache;

    RedirectService service() {
        return new RedirectService(repository, cache);
    }

    @Test
    void getRedirectReturnsNullWhenEntryHasExpired() throws Exception {
        when(cache.getValue("old123")).thenReturn(null);
        var row = new RedirectModel();
        row.setRedirectSlug("old123");
        row.setOriginalUrl(URI.create("https://example.com"));
        row.setExpiration(java.time.OffsetDateTime.now().minusMinutes(2));
        when(repository.get("old123")).thenReturn(row);

        var result = service().getRedirect("old123");

        assertThat(result).isNull();
        verify(cache, never()).setValue(any());
    }

    @Test
    void getRedirectServesEntryWithFutureExpiration() throws Exception {
        when(cache.getValue("abc123")).thenReturn(null);
        var row = new RedirectModel();
        row.setRedirectSlug("abc123");
        row.setOriginalUrl(URI.create("https://example.com"));
        row.setExpiration(java.time.OffsetDateTime.now().plusHours(1));
        when(repository.get("abc123")).thenReturn(row);

        var result = service().getRedirect("abc123");

        assertThat(result).isEqualTo(URI.create("https://example.com"));
        verify(cache).setValue(row);
    }

    @Test
    void getRedirectReturnsCachedUriWithoutHittingDatabase() throws Exception {
        when(cache.getValue("abc123")).thenReturn("https://cached.example.com");

        var result = service().getRedirect("abc123");

        assertThat(result).isEqualTo(URI.create("https://cached.example.com"));
        verifyNoInteractions(repository);
    }

    @Test
    void getRedirectFallsBackToDatabaseAndPopulatesCache() throws Exception {
        when(cache.getValue("abc123")).thenReturn(null);
        var row = new RedirectModel();
        row.setRedirectSlug("abc123");
        row.setOriginalUrl(URI.create("https://example.com"));
        when(repository.get("abc123")).thenReturn(row);

        var result = service().getRedirect("abc123");

        assertThat(result).isEqualTo(URI.create("https://example.com"));
        verify(cache).setValue(row);
    }

    @Test
    void getRedirectReturnsNullWhenSlugIsUnknown() throws Exception {
        when(cache.getValue("missing")).thenReturn(null);
        when(repository.get("missing")).thenReturn(null);

        var result = service().getRedirect("missing");

        assertThat(result).isNull();
        verify(cache, never()).setValue(any());
    }
}
