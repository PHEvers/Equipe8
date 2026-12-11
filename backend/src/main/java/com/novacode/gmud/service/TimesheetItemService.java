package com.novacode.gmud.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.TimesheetItemRequestDto;
import com.novacode.gmud.dto.response.TimesheetItemResponseDto;

public interface TimesheetItemService {

    Page<TimesheetItemResponseDto> findAll(Pageable pageable);

    Page<TimesheetItemResponseDto> findAll(
            Pageable pageable,
            UUID timesheetId,
            UUID tarefaId,
            UUID projetoId,
            UUID contratoId,
            UUID unidadeNegocioId,
            LocalDate dataTrabalho,
            String atividade,
            String tipoJornada,
            String status,
            Boolean faturavel,
            Boolean pago,
            Boolean aprovado);

    TimesheetItemResponseDto findById(UUID id);

    TimesheetItemResponseDto create(TimesheetItemRequestDto dto);

    TimesheetItemResponseDto update(UUID id, TimesheetItemRequestDto dto);

    void delete(UUID id);
}