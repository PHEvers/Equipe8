package com.novacode.gmud.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.novacode.gmud.dto.request.ClienteRequestDto;
import com.novacode.gmud.dto.response.ClienteResponseDto;
import com.novacode.gmud.model.Cliente;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ClienteMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "responsavelConta.id", source = "responsavelContaId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "contratos", ignore = true)
    Cliente toModel(ClienteRequestDto dto);

    @Mapping(target = "responsavelContaId", source = "responsavelConta.id")
    ClienteResponseDto toResponse(Cliente model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "responsavelConta.id", source = "responsavelContaId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "contratos", ignore = true)
    void updateModel(ClienteRequestDto dto, @MappingTarget Cliente model);
}