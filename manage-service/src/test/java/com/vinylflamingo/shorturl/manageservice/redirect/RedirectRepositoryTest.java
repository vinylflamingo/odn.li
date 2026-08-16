package com.vinylflamingo.shorturl.manageservice.redirect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedirectRepositoryTest {

    @Mock
    NamedParameterJdbcTemplate jdbcTemplate;

    @Mock
    JdbcOperations jdbcOperations;

    @Test
    void getReturnsNullWhenNoRowMatchesSlug() {
        when(jdbcTemplate.queryForObject(anyString(), any(SqlParameterSource.class), any(RowMapper.class)))
                .thenThrow(new EmptyResultDataAccessException(1));

        var result = new RedirectRepository(jdbcTemplate).get("missing");

        assertThat(result).isNull();
    }

    @Test
    void createReturnsRowsAffected() {
        when(jdbcTemplate.update(anyString(), any(SqlParameterSource.class))).thenReturn(1);

        var result = new RedirectRepository(jdbcTemplate).create(new RedirectModel());

        assertThat(result).isEqualTo(1);
    }

    @Test
    void getCountReturnsRowCount() {
        when(jdbcTemplate.getJdbcOperations()).thenReturn(jdbcOperations);
        when(jdbcOperations.queryForObject(anyString(), eq(Integer.class))).thenReturn(7);

        assertThat(new RedirectRepository(jdbcTemplate).getCount()).isEqualTo(7);
    }
}
