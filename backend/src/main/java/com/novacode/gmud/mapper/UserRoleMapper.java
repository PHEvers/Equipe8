package com.novacode.gmud.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.novacode.gmud.dto.request.UserRoleRequestDto;
import com.novacode.gmud.dto.response.UserRoleResponseDto;
import com.novacode.gmud.model.UserRole;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserRoleMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "role.id", source = "roleId")
    UserRole toModel(UserRoleRequestDto dto);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "roleId", source = "role.id")
    UserRoleResponseDto toResponse(UserRole model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "role.id", source = "roleId")
    void updateModel(UserRoleRequestDto dto, @MappingTarget UserRole model);
}