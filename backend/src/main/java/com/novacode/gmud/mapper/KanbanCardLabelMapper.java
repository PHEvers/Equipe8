package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.KanbanCardLabelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelResponseDto;
import com.novacode.gmud.model.KanbanCardLabel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface KanbanCardLabelMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "board.id", source = "boardId")
    KanbanCardLabel toModel(KanbanCardLabelRequestDto dto);

    @Mapping(target = "boardId", source = "board.id")
    KanbanCardLabelResponseDto toResponse(KanbanCardLabel model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "board.id", source = "boardId")
    void updateModel(KanbanCardLabelRequestDto dto, @MappingTarget KanbanCardLabel model);
}