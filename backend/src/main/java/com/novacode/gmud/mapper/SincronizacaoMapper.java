package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.SincronizacaoRequestDto;
import com.novacode.gmud.dto.response.SincronizacaoResponseDto;
import com.novacode.gmud.model.Sincronizacao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SincronizacaoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "integracao.id", source = "integracaoId")
    @Mapping(target = "criadoEm", ignore = true)
    Sincronizacao toModel(SincronizacaoRequestDto dto);

    @Mapping(target = "integracaoId", source = "integracao.id")
    SincronizacaoResponseDto toResponse(Sincronizacao model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "integracao.id", source = "integracaoId")
    @Mapping(target = "criadoEm", ignore = true)
    void updateModel(SincronizacaoRequestDto dto, @MappingTarget Sincronizacao model);
}