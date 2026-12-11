package com.novacode.gmud.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.novacode.gmud.dto.request.EquipeRequestDto;
import com.novacode.gmud.dto.response.EquipeResponseDto;
import com.novacode.gmud.model.Equipe;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EquipeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "membros", ignore = true)
    Equipe toModel(EquipeRequestDto dto);

    @Mapping(target = "unidadeNegocioId", source = "unidadeNegocio.id")
    EquipeResponseDto toResponse(Equipe model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "membros", ignore = true)
    void updateModel(EquipeRequestDto dto, @MappingTarget Equipe model);
}	