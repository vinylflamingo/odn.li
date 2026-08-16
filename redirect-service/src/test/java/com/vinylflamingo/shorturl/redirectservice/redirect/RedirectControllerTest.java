package com.vinylflamingo.shorturl.redirectservice.redirect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedirectControllerTest {

    @Mock
    RedirectService svc;

    @Test
    void getRedirectsToOriginalUrlWhenSlugIsKnown() throws Exception {
        when(svc.getRedirect("abc123")).thenReturn(URI.create("https://example.com"));

        var response = new RedirectController(svc).get("abc123");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FOUND);
        assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("https://example.com"));
    }

    @Test
    void getReturns404WhenSlugIsUnknown() throws Exception {
        when(svc.getRedirect("missing")).thenReturn(null);

        var response = new RedirectController(svc).get("missing");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void getReturns500WhenServiceThrows() throws Exception {
        when(svc.getRedirect("bad")).thenThrow(new RuntimeException("redis down"));

        var response = new RedirectController(svc).get("bad");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
