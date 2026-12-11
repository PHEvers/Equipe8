package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.TarefaRequestDto;
import com.novacode.gmud.dto.response.TarefaResponseDto;
import com.novacode.gmud.model.Tarefa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TarefaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "epico.id", source = "epicoId")
    @Mapping(target = "sprint.id", source = "sprintId")
    @Mapping(target = "integracao.id", source = "integracaoId")
    @Mapping(target = "tarefaPredecessora.id", source = "tarefaPredecessoraId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "responsaveis", ignore = true)
    Tarefa toModel(TarefaRequestDto dto);

    @Mapping(target = "projetoId", source = "projeto.id")
    @Mapping(target = "epicoId", source = "epico.id")
    @Mapping(target = "sprintId", source = "sprint.id")
    @Mapping(target = "integracaoId", source = "integracao.id")
    @Mapping(target = "tarefaPredecessoraId", source = "tarefaPredecessora.id")
    TarefaResponseDto toResponse(Tarefa model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "epico.id", source = "epicoId")
    @Mapping(target = "sprint.id", source = "sprintId")
    @Mapping(target = "integracao.id", source = "integracaoId")
    @Mapping(target = "tarefaPredecessora.id", source = "tarefaPredecessoraId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "responsaveis", ignore = true)
    void updateModel(TarefaRequestDto dto, @MappingTarget Tarefa model);
}