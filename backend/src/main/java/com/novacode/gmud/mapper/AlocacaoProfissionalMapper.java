package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.AlocacaoProfissionalRequestDto;
import com.novacode.gmud.dto.response.AlocacaoProfissionalResponseDto;
import com.novacode.gmud.model.AlocacaoProfissional;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AlocacaoProfissionalMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "contrato.id", source = "contratoId")
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "criadoEm", ignore = true)
    AlocacaoProfissional toModel(AlocacaoProfissionalRequestDto dto);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "contratoId", source = "contrato.id")
    @Mapping(target = "projetoId", source = "projeto.id")
    AlocacaoProfissionalResponseDto toResponse(AlocacaoProfissional model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "contrato.id", source = "contratoId")
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "criadoEm", ignore = true)
    void updateModel(AlocacaoProfissionalRequestDto dto, @MappingTarget AlocacaoProfissional model);
}