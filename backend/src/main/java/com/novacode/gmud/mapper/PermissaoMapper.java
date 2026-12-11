package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.PermissaoRequestDto;
import com.novacode.gmud.dto.response.PermissaoResponseDto;
import com.novacode.gmud.model.Permissao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PermissaoMapper {

    @Mapping(target = "id", ignore = true)
    Permissao toModel(PermissaoRequestDto dto);

    PermissaoResponseDto toResponse(Permissao model);

    @Mapping(target = "id", ignore = true)
    void updateModel(PermissaoRequestDto dto, @MappingTarget Permissao model);
}