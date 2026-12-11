package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.EpicoRequestDto;
import com.novacode.gmud.dto.response.EpicoResponseDto;
import com.novacode.gmud.model.Epico;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EpicoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "tarefas", ignore = true)
    Epico toModel(EpicoRequestDto dto);

    @Mapping(target = "projetoId", source = "projeto.id")
    EpicoResponseDto toResponse(Epico model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "tarefas", ignore = true)
    void updateModel(EpicoRequestDto dto, @MappingTarget Epico model);
}