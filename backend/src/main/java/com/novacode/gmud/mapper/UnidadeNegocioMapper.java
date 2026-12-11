package com.novacode.gmud.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.novacode.gmud.dto.request.UnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UnidadeNegocioResponseDto;
import com.novacode.gmud.model.UnidadeNegocio;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UnidadeNegocioMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "equipes", ignore = true)
    @Mapping(target = "projetos", ignore = true)
    UnidadeNegocio toModel(UnidadeNegocioRequestDto dto);

    UnidadeNegocioResponseDto toResponse(UnidadeNegocio model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "equipes", ignore = true)
    @Mapping(target = "projetos", ignore = true)
    void updateModel(UnidadeNegocioRequestDto dto, @MappingTarget UnidadeNegocio model);
}