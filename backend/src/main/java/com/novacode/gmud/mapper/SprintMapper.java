package com.novacode.gmud.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.novacode.gmud.dto.request.SprintRequestDto;
import com.novacode.gmud.dto.response.SprintResponseDto;
import com.novacode.gmud.model.Sprint;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SprintMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "equipe.id", source = "equipeId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "tarefas", ignore = true)
    Sprint toModel(SprintRequestDto dto);

    @Mapping(target = "unidadeNegocioId", source = "unidadeNegocio.id")
    @Mapping(target = "equipeId", source = "equipe.id")
    SprintResponseDto toResponse(Sprint model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "equipe.id", source = "equipeId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "tarefas", ignore = true)
    void updateModel(SprintRequestDto dto, @MappingTarget Sprint model);
}