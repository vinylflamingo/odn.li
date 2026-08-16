package com.vinylflamingo.shorturl.manageservice.redirect;

import com.vinylflamingo.shorturl.manageservice.dto.RedirectSchema;
import org.mapstruct.Mapper;

import java.net.URI;

@Mapper(componentModel = "spring")
public interface RedirectMapper {
    RedirectModel toEntity(RedirectSchema dto);
    RedirectSchema toDto(RedirectModel entity);

    default String map(URI value) {
        return value == null ? null : value.toString();
    }

    default URI map(String value) {
        return value == null ? null : URI.create(value);
    }
}
