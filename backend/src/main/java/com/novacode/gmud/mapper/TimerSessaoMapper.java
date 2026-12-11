package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.TimerSessaoRequestDto;
import com.novacode.gmud.dto.response.TimerSessaoResponseDto;
import com.novacode.gmud.model.TimerSessao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TimerSessaoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "pausas", ignore = true)
    TimerSessao toModel(TimerSessaoRequestDto dto);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "tarefaId", source = "tarefa.id")
    TimerSessaoResponseDto toResponse(TimerSessao model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "pausas", ignore = true)
    void updateModel(TimerSessaoRequestDto dto, @MappingTarget TimerSessao model);
}