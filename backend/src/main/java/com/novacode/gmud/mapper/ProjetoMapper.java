package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.ProjetoRequestDto;
import com.novacode.gmud.dto.response.ProjetoResponseDto;
import com.novacode.gmud.model.Projeto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProjetoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "equipe.id", source = "equipeId")
    @Mapping(target = "cliente.id", source = "clienteId")
    @Mapping(target = "contrato.id", source = "contratoId")
    @Mapping(target = "gestor.id", source = "gestorId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "epicos", ignore = true)
    @Mapping(target = "tarefas", ignore = true)
    Projeto toModel(ProjetoRequestDto dto);

    @Mapping(target = "unidadeNegocioId", source = "unidadeNegocio.id")
    @Mapping(target = "equipeId", source = "equipe.id")
    @Mapping(target = "clienteId", source = "cliente.id")
    @Mapping(target = "contratoId", source = "contrato.id")
    @Mapping(target = "gestorId", source = "gestor.id")
    ProjetoResponseDto toResponse(Projeto model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "equipe.id", source = "equipeId")
    @Mapping(target = "cliente.id", source = "clienteId")
    @Mapping(target = "contrato.id", source = "contratoId")
    @Mapping(target = "gestor.id", source = "gestorId")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "epicos", ignore = true)
    @Mapping(target = "tarefas", ignore = true)
    void updateModel(ProjetoRequestDto dto, @MappingTarget Projeto model);
}