package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.KanbanBoardRequestDto;
import com.novacode.gmud.dto.response.KanbanBoardResponseDto;
import com.novacode.gmud.model.KanbanBoard;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface KanbanBoardMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "equipe.id", source = "equipeId")
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "colunas", ignore = true)
    KanbanBoard toModel(KanbanBoardRequestDto dto);

    @Mapping(target = "unidadeNegocioId", source = "unidadeNegocio.id")
    @Mapping(target = "equipeId", source = "equipe.id")
    @Mapping(target = "projetoId", source = "projeto.id")
    KanbanBoardResponseDto toResponse(KanbanBoard model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "equipe.id", source = "equipeId")
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "colunas", ignore = true)
    void updateModel(KanbanBoardRequestDto dto, @MappingTarget KanbanBoard model);
}