package com.vinylflamingo.shorturl.manageservice.redirect;

import com.vinylflamingo.shorturl.manageservice.api.RedirectsApi;
import com.vinylflamingo.shorturl.manageservice.dto.RedirectSchema;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

@RestController
public class RedirectController implements RedirectsApi {

    private static final int MAX_ALIAS_LENGTH = 6;

    private static final Logger log = LoggerFactory.getLogger(RedirectController.class);

    private final RedirectService svc;

    public RedirectController(RedirectService svc) {
        this.svc = svc;
    }

    @Override
    public ResponseEntity<RedirectSchema> post(RedirectSchema redirectSchema) throws Exception {

        if (redirectSchema.getExpiration() != null
                && !redirectSchema.getExpiration().isAfter(OffsetDateTime.now())) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        if (Boolean.TRUE.equals(redirectSchema.getCustomAlias())) {
            var alias = redirectSchema.getRedirectSlug();
            if (alias == null || alias.isBlank() || alias.length() > MAX_ALIAS_LENGTH) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
        }

        try {
            if (Boolean.TRUE.equals(redirectSchema.getCustomAlias())) {
                var result = svc.createNewCustomRedirect(redirectSchema);

                if (result == null){
                    return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
                }
                else {
                    return new ResponseEntity<>(result, HttpStatus.ACCEPTED);
                }
            } else {
                var result = svc.createNewRedirect(redirectSchema);
                if (result == null){
                    return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
                }
                else {
                    return new ResponseEntity<>(result, HttpStatus.ACCEPTED);
                }
            }
        } catch (Exception e) {
            log.error("Failed to create redirect", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

