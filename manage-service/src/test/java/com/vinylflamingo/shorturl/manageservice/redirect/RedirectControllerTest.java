package com.vinylflamingo.shorturl.manageservice.redirect;

import com.vinylflamingo.shorturl.manageservice.dto.RedirectSchema;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedirectControllerTest {

    @Mock
    RedirectService svc;

    RedirectSchema request(Boolean customAlias) {
        var schema = new RedirectSchema();
        schema.setOriginalUrl(URI.create("https://example.com"));
        schema.setCustomAlias(customAlias);
        return schema;
    }

    @Test
    void postWithoutCustomAliasCreatesStandardRedirect() throws Exception {
        var created = request(null);
        created.setRedirectSlug("100000");
        when(svc.createNewRedirect(any())).thenReturn(created);

        var response = new RedirectController(svc).post(request(null));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(response.getBody()).isSameAs(created);
        verify(svc, never()).createNewCustomRedirect(any());
    }

    @Test
    void postReturns500WhenStandardCreateFails() throws Exception {
        when(svc.createNewRedirect(any())).thenReturn(null);

        var response = new RedirectController(svc).post(request(false));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void postWithCustomAliasCreatesCustomRedirect() throws Exception {
        var schema = request(true);
        schema.setRedirectSlug("mylink");
        when(svc.createNewCustomRedirect(any())).thenReturn(schema);

        var response = new RedirectController(svc).post(schema);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(response.getBody()).isSameAs(schema);
        verify(svc, never()).createNewRedirect(any());
    }

    @Test
    void postReturns400WhenCustomAliasIsRejected() throws Exception {
        var schema = request(true);
        schema.setRedirectSlug("mylink");
        when(svc.createNewCustomRedirect(any())).thenReturn(null);

        var response = new RedirectController(svc).post(schema);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void postReturns400WhenExpirationIsInThePast() throws Exception {
        var schema = request(null);
        schema.setExpiration(java.time.OffsetDateTime.now().minusHours(1));

        var response = new RedirectController(svc).post(schema);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(svc, never()).createNewRedirect(any());
        verify(svc, never()).createNewCustomRedirect(any());
    }

    @Test
    void postAcceptsExpirationInTheFuture() throws Exception {
        var schema = request(null);
        schema.setExpiration(java.time.OffsetDateTime.now().plusDays(1));
        when(svc.createNewRedirect(any())).thenReturn(schema);

        var response = new RedirectController(svc).post(schema);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
    }

    @Test
    void postReturns400WhenAliasIsLongerThanSixCharacters() throws Exception {
        var schema = request(true);
        schema.setRedirectSlug("seven77");

        var response = new RedirectController(svc).post(schema);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(svc, never()).createNewCustomRedirect(any());
    }

    @Test
    void postReturns400WhenAliasIsBlank() throws Exception {
        var schema = request(true);
        schema.setRedirectSlug("  ");

        var response = new RedirectController(svc).post(schema);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(svc, never()).createNewCustomRedirect(any());
    }

    @Test
    void postAcceptsSixCharacterAlias() throws Exception {
        var schema = request(true);
        schema.setRedirectSlug("mylink");
        when(svc.createNewCustomRedirect(any())).thenReturn(schema);

        var response = new RedirectController(svc).post(schema);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
    }

    @Test
    void postReturns500WhenServiceThrows() throws Exception {
        when(svc.createNewRedirect(any())).thenThrow(new RuntimeException("db down"));

        var response = new RedirectController(svc).post(request(null));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
