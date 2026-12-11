package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.RiscoProjetoRequestDto;
import com.novacode.gmud.dto.response.RiscoProjetoResponseDto;
import com.novacode.gmud.model.RiscoProjeto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RiscoProjetoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "identificadoEm", ignore = true)
    RiscoProjeto toModel(RiscoProjetoRequestDto dto);

    @Mapping(target = "projetoId", source = "projeto.id")
    RiscoProjetoResponseDto toResponse(RiscoProjeto model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "identificadoEm", ignore = true)
    void updateModel(RiscoProjetoRequestDto dto, @MappingTarget RiscoProjeto model);
}