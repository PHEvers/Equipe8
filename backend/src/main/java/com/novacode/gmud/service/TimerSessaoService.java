package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.TimerSessaoRequestDto;
import com.novacode.gmud.dto.response.TimerSessaoResponseDto;

public interface TimerSessaoService {

    Page<TimerSessaoResponseDto> findAll(Pageable pageable);

    Page<TimerSessaoResponseDto> findAll(
            Pageable pageable, UUID userId, UUID tarefaId, String status);

    TimerSessaoResponseDto findById(UUID id);

    TimerSessaoResponseDto create(TimerSessaoRequestDto dto);

    TimerSessaoResponseDto update(UUID id, TimerSessaoRequestDto dto);

    void delete(UUID id);
}