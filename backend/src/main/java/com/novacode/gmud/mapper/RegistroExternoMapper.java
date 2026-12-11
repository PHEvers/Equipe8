package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.RegistroExternoRequestDto;
import com.novacode.gmud.dto.response.RegistroExternoResponseDto;
import com.novacode.gmud.model.RegistroExterno;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RegistroExternoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "integracao.id", source = "integracaoId")
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "sincronizadoEm", ignore = true)
    RegistroExterno toModel(RegistroExternoRequestDto dto);

    @Mapping(target = "integracaoId", source = "integracao.id")
    @Mapping(target = "tarefaId", source = "tarefa.id")
    RegistroExternoResponseDto toResponse(RegistroExterno model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "integracao.id", source = "integracaoId")
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "sincronizadoEm", ignore = true)
    void updateModel(RegistroExternoRequestDto dto, @MappingTarget RegistroExterno model);
}