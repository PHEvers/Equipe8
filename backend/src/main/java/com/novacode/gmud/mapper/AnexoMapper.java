package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.AnexoRequestDto;
import com.novacode.gmud.dto.response.AnexoResponseDto;
import com.novacode.gmud.model.Anexo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AnexoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "kanbanCard.id", source = "kanbanCardId")
    @Mapping(target = "timesheetItem.id", source = "timesheetItemId")
    @Mapping(target = "enviadoPor.id", source = "enviadoPor")
    @Mapping(target = "criadoEm", ignore = true)
    Anexo toModel(AnexoRequestDto dto);

    @Mapping(target = "tarefaId", source = "tarefa.id")
    @Mapping(target = "kanbanCardId", source = "kanbanCard.id")
    @Mapping(target = "timesheetItemId", source = "timesheetItem.id")
    @Mapping(target = "enviadoPor", source = "enviadoPor.id")
    AnexoResponseDto toResponse(Anexo model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "kanbanCard.id", source = "kanbanCardId")
    @Mapping(target = "timesheetItem.id", source = "timesheetItemId")
    @Mapping(target = "enviadoPor.id", source = "enviadoPor")
    @Mapping(target = "criadoEm", ignore = true)
    void updateModel(AnexoRequestDto dto, @MappingTarget Anexo model);
}