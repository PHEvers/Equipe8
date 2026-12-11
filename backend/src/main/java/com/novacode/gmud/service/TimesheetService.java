package com.novacode.gmud.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.TimesheetRequestDto;
import com.novacode.gmud.dto.response.TimesheetResponseDto;

public interface TimesheetService {

    Page<TimesheetResponseDto> findAll(Pageable pageable);

    Page<TimesheetResponseDto> findAll(
            Pageable pageable,
            UUID userId,
            UUID aprovadoPorId,
            String status,
            LocalDate periodoInicioApos,
            LocalDate periodoFimAte);

    TimesheetResponseDto findById(UUID id);

    TimesheetResponseDto create(TimesheetRequestDto dto);

    TimesheetResponseDto update(UUID id, TimesheetRequestDto dto);

    void delete(UUID id);
}