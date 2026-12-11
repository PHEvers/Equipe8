package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.IntegracaoRequestDto;
import com.novacode.gmud.dto.response.IntegracaoResponseDto;
import com.novacode.gmud.model.Integracao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface IntegracaoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "equipe.id", source = "equipeId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "sincronizacoes", ignore = true)
    Integracao toModel(IntegracaoRequestDto dto);

    @Mapping(target = "unidadeNegocioId", source = "unidadeNegocio.id")
    @Mapping(target = "equipeId", source = "equipe.id")
    IntegracaoResponseDto toResponse(Integracao model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "equipe.id", source = "equipeId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "sincronizacoes", ignore = true)
    void updateModel(IntegracaoRequestDto dto, @MappingTarget Integracao model);
}