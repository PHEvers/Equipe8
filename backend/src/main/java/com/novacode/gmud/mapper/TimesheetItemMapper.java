package com.novacode.gmud.mapper;

import com.novacode.gmud.dto.request.TimesheetItemRequestDto;
import com.novacode.gmud.dto.response.TimesheetItemResponseDto;
import com.novacode.gmud.model.TimesheetItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TimesheetItemMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "timesheet.id", source = "timesheetId")
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "contrato.id", source = "contratoId")
    @Mapping(target = "alocacao.id", source = "alocacaoId")
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "timerSessao.id", source = "timerSessaoId")
    @Mapping(target = "aprovadoPor.id", source = "aprovadoPor")
    @Mapping(target = "valorBillable", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    TimesheetItem toModel(TimesheetItemRequestDto dto);

    @Mapping(target = "timesheetId", source = "timesheet.id")
    @Mapping(target = "tarefaId", source = "tarefa.id")
    @Mapping(target = "projetoId", source = "projeto.id")
    @Mapping(target = "contratoId", source = "contrato.id")
    @Mapping(target = "alocacaoId", source = "alocacao.id")
    @Mapping(target = "unidadeNegocioId", source = "unidadeNegocio.id")
    @Mapping(target = "timerSessaoId", source = "timerSessao.id")
    @Mapping(target = "aprovadoPor", source = "aprovadoPor.id")
    TimesheetItemResponseDto toResponse(TimesheetItem model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "timesheet.id", source = "timesheetId")
    @Mapping(target = "tarefa.id", source = "tarefaId")
    @Mapping(target = "projeto.id", source = "projetoId")
    @Mapping(target = "contrato.id", source = "contratoId")
    @Mapping(target = "alocacao.id", source = "alocacaoId")
    @Mapping(target = "unidadeNegocio.id", source = "unidadeNegocioId")
    @Mapping(target = "timerSessao.id", source = "timerSessaoId")
    @Mapping(target = "aprovadoPor.id", source = "aprovadoPor")
    @Mapping(target = "valorBillable", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    void updateModel(TimesheetItemRequestDto dto, @MappingTarget TimesheetItem model);
}