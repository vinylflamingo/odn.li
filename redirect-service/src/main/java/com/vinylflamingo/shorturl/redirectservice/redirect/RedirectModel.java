package com.vinylflamingo.shorturl.redirectservice.redirect;

import java.net.URI;
import java.time.OffsetDateTime;

public class RedirectModel {

    private int id;
    private URI originalUrl;
    private String redirectSlug;
    private OffsetDateTime expiration;
    private OffsetDateTime created;
    private Boolean customAlias;


    public int getId() {
        return id;
    }
    public void setId(int id) { this.id = id; }

    public URI getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(URI originalUrl) {
        this.originalUrl = originalUrl;
    }

    public String getRedirectSlug() {
        return redirectSlug;
    }

    public void setRedirectSlug(String redirectSlug) {
        this.redirectSlug = redirectSlug;
    }

    public OffsetDateTime getExpiration() {
        return expiration;
    }

    public void setExpiration(OffsetDateTime expiration) {
        this.expiration = expiration;
    }

    public OffsetDateTime getCreated() {
        return created;
    }
    public void setCreated(OffsetDateTime created) { this.created = created; }

    public Boolean getCustomAlias() {
        return customAlias;
    }

    public void setCustomAlias(Boolean customAlias) {
        this.customAlias = customAlias;
    }
}
