package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.KanbanCardHistoricoRequestDto;
import com.novacode.gmud.dto.response.KanbanCardHistoricoResponseDto;
import com.novacode.gmud.model.KanbanCardHistorico;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface KanbanCardHistoricoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "card.id", source = "cardId")
    @Mapping(target = "colunaOrigem.id", source = "colunaOrigemId")
    @Mapping(target = "colunaDestino.id", source = "colunaDestinoId")
    @Mapping(target = "usuario.id", source = "usuarioId")
    KanbanCardHistorico toModel(KanbanCardHistoricoRequestDto dto);

    @Mapping(target = "cardId", source = "card.id")
    @Mapping(target = "colunaOrigemId", source = "colunaOrigem.id")
    @Mapping(target = "colunaDestinoId", source = "colunaDestino.id")
    @Mapping(target = "usuarioId", source = "usuario.id")
    KanbanCardHistoricoResponseDto toResponse(KanbanCardHistorico model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "card.id", source = "cardId")
    @Mapping(target = "colunaOrigem.id", source = "colunaOrigemId")
    @Mapping(target = "colunaDestino.id", source = "colunaDestinoId")
    @Mapping(target = "usuario.id", source = "usuarioId")
    void updateModel(KanbanCardHistoricoRequestDto dto, @MappingTarget KanbanCardHistorico model);
}