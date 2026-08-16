package com.vinylflamingo.shorturl.manageservice.redirect;

import com.vinylflamingo.shorturl.manageservice.dto.RedirectSchema;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedirectServiceTest {

    @Mock
    RedirectRepository repository;

    @Mock
    RedisRedirectCounter counter;

    RedirectService service() {
        return new RedirectService(repository, new RedirectMapperImpl(), counter);
    }

    RedirectSchema request() {
        var schema = new RedirectSchema();
        schema.setOriginalUrl(URI.create("https://example.com"));
        return schema;
    }

    RedirectModel storedRow(String slug) {
        var row = new RedirectModel();
        row.setId(1);
        row.setOriginalUrl("https://example.com");
        row.setRedirectSlug(slug);
        return row;
    }

    @Test
    void createNewRedirectScramblesCounterIntoSixCharSlug() {
        when(counter.next()).thenReturn(1L);
        when(repository.create(any())).thenReturn(1);
        when(repository.get("06xXUj")).thenReturn(storedRow("06xXUj"));

        var result = service().createNewRedirect(request());

        assertThat(result).isNotNull();
        assertThat(result.getRedirectSlug()).isEqualTo("06xXUj");
        assertThat(result.getOriginalUrl()).isEqualTo(URI.create("https://example.com"));
    }

    @Test
    void createNewRedirectKeepsSlugsSixCharsForCountersBeyondTheSlugSpace() {
        when(counter.next()).thenReturn(9_999_999_999_999L);
        when(repository.create(any())).thenReturn(1);
        when(repository.get("mHIWJX")).thenReturn(storedRow("mHIWJX"));

        var result = service().createNewRedirect(request());

        assertThat(result.getRedirectSlug()).isEqualTo("mHIWJX");
    }

    @Test
    void createNewRedirectRetriesWithNextCounterValueOnCollision() {
        when(counter.next()).thenReturn(1L, 2L);
        List<String> attemptedSlugs = new ArrayList<>();
        when(repository.create(any())).thenAnswer(invocation -> {
            attemptedSlugs.add(((RedirectModel) invocation.getArgument(0)).getRedirectSlug());
            return attemptedSlugs.size() < 2 ? 0 : 1;
        });
        when(repository.get("0d5VOC")).thenReturn(storedRow("0d5VOC"));

        var result = service().createNewRedirect(request());

        assertThat(attemptedSlugs).containsExactly("06xXUj", "0d5VOC");
        assertThat(result.getRedirectSlug()).isEqualTo("0d5VOC");
    }

    @Test
    void createNewRedirectGivesUpAfterElevenFailedAttempts() {
        when(counter.next()).thenReturn(1L);
        when(repository.create(any())).thenReturn(0);

        var result = service().createNewRedirect(request());

        assertThat(result).isNull();
        verify(repository, times(11)).create(any());
    }

    @Test
    void createNewCustomRedirectCreatesWhenSlugIsFree() {
        var schema = request();
        schema.setRedirectSlug("my-alias");
        schema.setCustomAlias(true);
        when(repository.get("my-alias")).thenReturn(null, storedRow("my-alias"));
        when(repository.create(any())).thenReturn(1);

        var result = service().createNewCustomRedirect(schema);

        assertThat(result).isNotNull();
        assertThat(result.getRedirectSlug()).isEqualTo("my-alias");
    }

    @Test
    void createNewCustomRedirectRejectsWhenSlugAlreadyTaken() {
        var schema = request();
        schema.setRedirectSlug("my-alias");
        schema.setCustomAlias(true);
        when(repository.get("my-alias")).thenReturn(storedRow("my-alias"));

        var result = service().createNewCustomRedirect(schema);

        assertThat(result).isNull();
        verify(repository, never()).create(any());
    }
}
