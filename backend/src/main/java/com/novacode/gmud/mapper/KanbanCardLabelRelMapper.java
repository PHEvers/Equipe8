package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.KanbanCardLabelRelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelRelResponseDto;
import com.novacode.gmud.model.KanbanCardLabelRel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface KanbanCardLabelRelMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "card.id", source = "cardId")
    @Mapping(target = "label.id", source = "labelId")
    KanbanCardLabelRel toModel(KanbanCardLabelRelRequestDto dto);

    @Mapping(target = "cardId", source = "card.id")
    @Mapping(target = "labelId", source = "label.id")
    KanbanCardLabelRelResponseDto toResponse(KanbanCardLabelRel model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "card.id", source = "cardId")
    @Mapping(target = "label.id", source = "labelId")
    void updateModel(KanbanCardLabelRelRequestDto dto, @MappingTarget KanbanCardLabelRel model);
}