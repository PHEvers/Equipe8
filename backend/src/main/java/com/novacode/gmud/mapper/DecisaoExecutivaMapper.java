package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.DecisaoExecutivaRequestDto;
import com.novacode.gmud.dto.response.DecisaoExecutivaResponseDto;
import com.novacode.gmud.model.DecisaoExecutiva;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DecisaoExecutivaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "sobreposicao.id", source = "sobreposicaoId")
    @Mapping(target = "risco.id", source = "riscoId")
    @Mapping(target = "decididoPor.id", source = "decididoPor")
    @Mapping(target = "decididoEm", ignore = true)
    DecisaoExecutiva toModel(DecisaoExecutivaRequestDto dto);

    @Mapping(target = "unidadeNegocioId", source = "unidadeNegocio.id")
    @Mapping(target = "projetoId", source = "projeto.id")
    @Mapping(target = "sobreposicaoId", source = "sobreposicao.id")
    @Mapping(target = "riscoId", source = "risco.id")
    @Mapping(target = "decididoPor", source = "decididoPor.id")
    DecisaoExecutivaResponseDto toResponse(DecisaoExecutiva model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "sobreposicao.id", source = "sobreposicaoId")
    @Mapping(target = "risco.id", source = "riscoId")
    @Mapping(target = "decididoPor.id", source = "decididoPor")
    @Mapping(target = "decididoEm", ignore = true)
    void updateModel(DecisaoExecutivaRequestDto dto, @MappingTarget DecisaoExecutiva model);
}