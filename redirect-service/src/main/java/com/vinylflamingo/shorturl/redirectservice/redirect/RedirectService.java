package com.vinylflamingo.shorturl.redirectservice.redirect;

import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.OffsetDateTime;

@Service
public class RedirectService {
    private final RedirectRepository repository;
    private final RedisRedirectCache cache;

    public RedirectService(
            RedirectRepository repository,
            RedisRedirectCache cache
    ) {
        this.repository = repository;
        this.cache = cache;
    }

    public URI getRedirect(String slug) throws URISyntaxException {
        var result = cache.getValue(slug);
        if (result == null) {
            var data = repository.get(slug);
            if (data == null){
                return null;
            }
            if (data.getExpiration() != null && !data.getExpiration().isAfter(OffsetDateTime.now())) {
                return null;
            }
            cache.setValue(data);
            return data.getOriginalUrl();
        }
        return new URI(result);
    }
}

