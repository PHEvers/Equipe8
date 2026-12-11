package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.KanbanColunaRequestDto;
import com.novacode.gmud.dto.response.KanbanColunaResponseDto;
import com.novacode.gmud.model.KanbanColuna;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface KanbanColunaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "board.id", source = "boardId")
    @Mapping(target = "criadoEm", ignore = true)
    KanbanColuna toModel(KanbanColunaRequestDto dto);

    @Mapping(target = "boardId", source = "board.id")
    KanbanColunaResponseDto toResponse(KanbanColuna model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "board.id", source = "boardId")
    @Mapping(target = "criadoEm", ignore = true)
    void updateModel(KanbanColunaRequestDto dto, @MappingTarget KanbanColuna model);
}