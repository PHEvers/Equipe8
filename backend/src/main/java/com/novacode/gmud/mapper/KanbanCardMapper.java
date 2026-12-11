package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.KanbanCardRequestDto;
import com.novacode.gmud.dto.response.KanbanCardResponseDto;
import com.novacode.gmud.model.KanbanCard;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface KanbanCardMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "board.id", source = "boardId")
    @Mapping(target = "coluna.id", source = "colunaId")
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "dataEntradaColuna", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "historico", ignore = true)
    @Mapping(target = "comentarios", ignore = true)
    KanbanCard toModel(KanbanCardRequestDto dto);

    @Mapping(target = "boardId", source = "board.id")
    @Mapping(target = "colunaId", source = "coluna.id")
    @Mapping(target = "tarefaId", source = "tarefa.id")
    KanbanCardResponseDto toResponse(KanbanCard model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "board.id", source = "boardId")
    @Mapping(target = "coluna.id", source = "colunaId")
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "dataEntradaColuna", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "historico", ignore = true)
    @Mapping(target = "comentarios", ignore = true)
    void updateModel(KanbanCardRequestDto dto, @MappingTarget KanbanCard model);
}