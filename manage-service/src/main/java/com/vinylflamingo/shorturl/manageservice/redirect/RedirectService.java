package com.vinylflamingo.shorturl.manageservice.redirect;

import com.vinylflamingo.shorturl.manageservice.dto.RedirectSchema;
import org.springframework.stereotype.Service;

@Service
public class RedirectService {
    private static final long SLUG_SPACE = 56_800_235_584L;
    private static final long MULTIPLIER = 96_753_127L;
    private static final String SLUG_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final RedirectRepository repository;
    private final RedirectMapper mapper;
    private final RedisRedirectCounter counter;

    public RedirectService(
        RedirectRepository repository,
        RedirectMapper mapper,
        RedisRedirectCounter counter
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.counter = counter;
    }

    public RedirectSchema createNewRedirect(RedirectSchema request) {
        var entity = mapper.toEntity(request);

        /// Retry up to ten times to get unique slugs.
        /// Collisions should be very rare, but are still possible.
        /// mainly for the case where a custom alias has already
        /// taken a slug.
        for(int i = 0; i < 11; i++) {
            var count = counter.next();
            var scrambled = (count % SLUG_SPACE) * MULTIPLIER % SLUG_SPACE;
            var slug = encodeSlug(scrambled);
            entity.setRedirectSlug(slug);

            var success = repository.create(entity);
            if (success == 1) {
                entity = repository.get(slug);
                return mapper.toDto(entity);
            }
        }
        return null;
    }

    private String encodeSlug(long value) {
        var sb = new StringBuilder("000000");
        for (int i = 5; i >= 0 && value > 0; i--) {
            sb.setCharAt(i, SLUG_CHARS.charAt((int) (value % 62)));
            value /= 62;
        }
        return sb.toString();
    }

    public RedirectSchema createNewCustomRedirect(RedirectSchema request){
        var existing = repository.get(request.getRedirectSlug());
        if (existing != null){
            return null;
        }

        var entity = mapper.toEntity(request);
        var success = repository.create(entity);

        if (success > 0) {
            entity = repository.get(request.getRedirectSlug());
            return mapper.toDto(entity);
        }
        else {
            return null;
        }

    }


//    public RedirectSchema getRedirect(RedirectSchema request) {
//        var entity = mapper.toEntity(request);
//        entity = repository.get(entity.getRedirectSlug());
//        return mapper.toDto(entity);
//
//    }

}

