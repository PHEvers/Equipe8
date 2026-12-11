package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.RoleRequestDto;
import com.novacode.gmud.dto.response.RoleResponseDto;
import com.novacode.gmud.model.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RoleMapper {

    @Mapping(target = "id", ignore = true)
    Role toModel(RoleRequestDto dto);

    RoleResponseDto toResponse(Role model);

    @Mapping(target = "id", ignore = true)
    void updateModel(RoleRequestDto dto, @MappingTarget Role model);
}