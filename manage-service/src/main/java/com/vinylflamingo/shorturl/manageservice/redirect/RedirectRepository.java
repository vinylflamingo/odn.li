package com.vinylflamingo.shorturl.manageservice.redirect;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.stereotype.Repository;

import java.util.Collections;

@Repository
public class RedirectRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public RedirectRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    /// Creates a new redirect in the database.
    /// @param redirectModel
    /// The redirect data to save
    /// @return
    /// The amount of rows affected (should be 1).
    public int create(RedirectModel redirectModel) {
        String sql = """
        INSERT into redirects (
            original_url, redirect_slug, expiration, created, custom_alias
        ) VALUES (
            :originalUrl, :redirectSlug, :expiration, :created, :customAlias
        )
        """;
        BeanPropertySqlParameterSource parameterSource = new BeanPropertySqlParameterSource(redirectModel);
        return jdbcTemplate.update(sql, parameterSource);
    }

    /// Gets the redirect using the slug.
    /// @param slug
    /// The slug assigned to the redirect.
    /// @return
    /// The full row retrieved from the slug.
    public RedirectModel get(String slug) {
        String sql = """
        SELECT * FROM redirects WHERE redirect_slug = :slug
        """;

        MapSqlParameterSource params = new MapSqlParameterSource("slug", slug);
        try {
            return jdbcTemplate.queryForObject(sql, params, new BeanPropertyRowMapper<>(RedirectModel.class));
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Integer getCount() {
        String sql = """
        SELECT COUNT(*) FROM redirects
        """;
        return jdbcTemplate.getJdbcOperations().queryForObject(sql,Integer.class);
    }

}
