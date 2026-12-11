package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.TarefaResponsavelRequestDto;
import com.novacode.gmud.dto.response.TarefaResponsavelResponseDto;
import com.novacode.gmud.model.TarefaResponsavel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TarefaResponsavelMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "atribuidoEm", ignore = true)
    TarefaResponsavel toModel(TarefaResponsavelRequestDto dto);

    @Mapping(target = "tarefaId", source = "tarefa.id")
    @Mapping(target = "userId", source = "user.id")
    TarefaResponsavelResponseDto toResponse(TarefaResponsavel model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "atribuidoEm", ignore = true)
    void updateModel(TarefaResponsavelRequestDto dto, @MappingTarget TarefaResponsavel model);
}