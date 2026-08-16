package com.vinylflamingo.shorturl.redirectservice.redirect;

import com.vinylflamingo.shorturl.redirectservice.api.RedirectsApi;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class RedirectController implements RedirectsApi {

    private final RedirectService svc;

    public RedirectController(RedirectService svc) {
        this.svc = svc;
    }

    @Override
    public ResponseEntity<Void> get(String slug) throws Exception {
        try {
            URI target = svc.getRedirect(slug);

            if (target == null){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            else {
                return ResponseEntity
                        .status(HttpStatus.FOUND)
                        .location(target)
                        .build();
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }
}

