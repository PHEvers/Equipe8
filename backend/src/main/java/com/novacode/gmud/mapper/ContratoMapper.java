package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.ContratoRequestDto;
import com.novacode.gmud.dto.response.ContratoResponseDto;
import com.novacode.gmud.model.Contrato;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ContratoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente.id", source = "clienteId")
    @Mapping(target = "criadoEm", ignore = true)
    Contrato toModel(ContratoRequestDto dto);

    @Mapping(target = "clienteId", source = "cliente.id")
    ContratoResponseDto toResponse(Contrato model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente.id", source = "clienteId")
    @Mapping(target = "criadoEm", ignore = true)
    void updateModel(ContratoRequestDto dto, @MappingTarget Contrato model);
}