package com.novacode.gmud.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.novacode.gmud.dto.request.AppUserRequestDto;
import com.novacode.gmud.dto.response.AppUserResponseDto;
import com.novacode.gmud.model.AppUser;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AppUserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gestor.id", source = "gestorId")
    @Mapping(target = "totpSecretEncrypted", ignore = true)
    @Mapping(target = "mfaLastAcceptedTimeStep", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "subordinados", ignore = true)
    @Mapping(target = "unidadesNegocio", ignore = true)
    AppUser toModel(AppUserRequestDto dto);

    @Mapping(target = "gestorId", source = "gestor.id")
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "permissoes", ignore = true)
    AppUserResponseDto toResponse(AppUser model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gestor.id", source = "gestorId")
    @Mapping(target = "totpSecretEncrypted", ignore = true)
    @Mapping(target = "mfaLastAcceptedTimeStep", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "subordinados", ignore = true)
    @Mapping(target = "unidadesNegocio", ignore = true)
    void updateModel(AppUserRequestDto dto, @MappingTarget AppUser model);
}