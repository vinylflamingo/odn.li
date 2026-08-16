package com.vinylflamingo.shorturl.redirectservice.redirect;

import com.vinylflamingo.shorturl.redirectservice.dto.RedirectSchema;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RedirectMapper {
    RedirectModel toEntity(RedirectSchema dto);
    RedirectSchema toDto(RedirectModel entity);
}
