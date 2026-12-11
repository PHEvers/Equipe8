package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.SobreposicaoEscopoRequestDto;
import com.novacode.gmud.dto.response.SobreposicaoEscopoResponseDto;
import com.novacode.gmud.model.SobreposicaoEscopo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SobreposicaoEscopoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projetoOrigem.id", source = "projetoOrigemId")
    @Mapping(target = "projetoDestino.id", source = "projetoDestinoId")
    @Mapping(target = "detectadoEm", ignore = true)
    SobreposicaoEscopo toModel(SobreposicaoEscopoRequestDto dto);

    @Mapping(target = "projetoOrigemId", source = "projetoOrigem.id")
    @Mapping(target = "projetoDestinoId", source = "projetoDestino.id")
    SobreposicaoEscopoResponseDto toResponse(SobreposicaoEscopo model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projetoOrigem.id", source = "projetoOrigemId")
    @Mapping(target = "projetoDestino.id", source = "projetoDestinoId")
    @Mapping(target = "detectadoEm", ignore = true)
    void updateModel(SobreposicaoEscopoRequestDto dto, @MappingTarget SobreposicaoEscopo model);
}