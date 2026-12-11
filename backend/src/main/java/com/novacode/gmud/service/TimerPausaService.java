package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.TimerPausaRequestDto;
import com.novacode.gmud.dto.response.TimerPausaResponseDto;

public interface TimerPausaService {

    Page<TimerPausaResponseDto> findAll(Pageable pageable);

    Page<TimerPausaResponseDto> findAll(
            Pageable pageable, UUID timerSessaoId, Boolean emAndamento);

    TimerPausaResponseDto findById(UUID id);

    TimerPausaResponseDto create(TimerPausaRequestDto dto);

    TimerPausaResponseDto update(UUID id, TimerPausaRequestDto dto);

    void delete(UUID id);
}