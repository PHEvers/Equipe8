package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.SprintRequestDto;
import com.novacode.gmud.dto.response.SprintResponseDto;

public interface SprintService {

    Page<SprintResponseDto> findAll(Pageable pageable);

    Page<SprintResponseDto> findAll(
            Pageable pageable, UUID unidadeNegocioId, UUID equipeId, String nome, String status);

    SprintResponseDto findById(UUID id);

    SprintResponseDto create(SprintRequestDto dto);

    SprintResponseDto update(UUID id, SprintRequestDto dto);

    void delete(UUID id);
}