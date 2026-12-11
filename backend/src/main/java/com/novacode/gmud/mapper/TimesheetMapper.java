package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.TimesheetRequestDto;
import com.novacode.gmud.dto.response.TimesheetResponseDto;
import com.novacode.gmud.model.Timesheet;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TimesheetMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "aprovadoPor.id", source = "aprovadoPor")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "itens", ignore = true)
    Timesheet toModel(TimesheetRequestDto dto);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "aprovadoPor", source = "aprovadoPor.id")
    TimesheetResponseDto toResponse(Timesheet model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "aprovadoPor.id", source = "aprovadoPor")
    @Mapping(target = "criadoEm", ignore = true)
    @Mapping(target = "atualizadoEm", ignore = true)
    @Mapping(target = "itens", ignore = true)
    void updateModel(TimesheetRequestDto dto, @MappingTarget Timesheet model);
}