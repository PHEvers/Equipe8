package com.novacode.gmud.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.novacode.gmud.dto.request.RolePermissaoRequestDto;
import com.novacode.gmud.dto.response.RolePermissaoResponseDto;
import com.novacode.gmud.model.RolePermissao;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RolePermissaoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role.id", source = "roleId")
    @Mapping(target = "permissao.id", source = "permissaoId")
    RolePermissao toModel(RolePermissaoRequestDto dto);

    @Mapping(target = "roleId", source = "role.id")
    @Mapping(target = "permissaoId", source = "permissao.id")
    RolePermissaoResponseDto toResponse(RolePermissao model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role.id", source = "roleId")
    @Mapping(target = "permissao.id", source = "permissaoId")
    void updateModel(RolePermissaoRequestDto dto, @MappingTarget RolePermissao model);
}