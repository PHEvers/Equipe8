package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.KanbanCardComentarioRequestDto;
import com.novacode.gmud.dto.response.KanbanCardComentarioResponseDto;
import com.novacode.gmud.model.KanbanCardComentario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface KanbanCardComentarioMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "card.id", source = "cardId")
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "criadoEm", ignore = true)
    KanbanCardComentario toModel(KanbanCardComentarioRequestDto dto);

    @Mapping(target = "cardId", source = "card.id")
    @Mapping(target = "userId", source = "user.id")
    KanbanCardComentarioResponseDto toResponse(KanbanCardComentario model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "card.id", source = "cardId")
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "criadoEm", ignore = true)
    void updateModel(KanbanCardComentarioRequestDto dto, @MappingTarget KanbanCardComentario model);
}