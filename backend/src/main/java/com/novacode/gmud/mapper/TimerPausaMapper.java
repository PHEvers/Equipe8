package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.TimerPausaRequestDto;
import com.novacode.gmud.dto.response.TimerPausaResponseDto;
import com.novacode.gmud.model.TimerPausa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TimerPausaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "timerSessao.id", source = "timerSessaoId")
    TimerPausa toModel(TimerPausaRequestDto dto);

    @Mapping(target = "timerSessaoId", source = "timerSessao.id")
    TimerPausaResponseDto toResponse(TimerPausa model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "timerSessao.id", source = "timerSessaoId")
    void updateModel(TimerPausaRequestDto dto, @MappingTarget TimerPausa model);
}