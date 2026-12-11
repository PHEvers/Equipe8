package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.EquipeMembroRequestDto;
import com.novacode.gmud.dto.response.EquipeMembroResponseDto;
import com.novacode.gmud.model.EquipeMembro;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EquipeMembroMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "equipe.id", source = "equipeId")
    @Mapping(target = "user.id", source = "userId")
    EquipeMembro toModel(EquipeMembroRequestDto dto);

    @Mapping(target = "equipeId", source = "equipe.id")
    @Mapping(target = "userId", source = "user.id")
    EquipeMembroResponseDto toResponse(EquipeMembro model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "equipe.id", source = "equipeId")
    @Mapping(target = "user.id", source = "userId")
    void updateModel(EquipeMembroRequestDto dto, @MappingTarget EquipeMembro model);
}