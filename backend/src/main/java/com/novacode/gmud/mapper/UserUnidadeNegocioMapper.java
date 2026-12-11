package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.UserUnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UserUnidadeNegocioResponseDto;
import com.novacode.gmud.model.UserUnidadeNegocio;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserUnidadeNegocioMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    UserUnidadeNegocio toModel(UserUnidadeNegocioRequestDto dto);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "unidadeNegocioId", source = "unidadeNegocio.id")
    UserUnidadeNegocioResponseDto toResponse(UserUnidadeNegocio model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    void updateModel(UserUnidadeNegocioRequestDto dto, @MappingTarget UserUnidadeNegocio model);
}