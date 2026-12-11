package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.RiscoProjetoRequestDto;
import com.novacode.gmud.dto.response.RiscoProjetoResponseDto;

public interface RiscoProjetoService {

    Page<RiscoProjetoResponseDto> findAll(Pageable pageable);

    Page<RiscoProjetoResponseDto> findAll(
            Pageable pageable,
            UUID projetoId,
            String titulo,
            String causaRaiz,
            String severidade,
            String status);

    RiscoProjetoResponseDto findById(UUID id);

    RiscoProjetoResponseDto create(RiscoProjetoRequestDto dto);

    RiscoProjetoResponseDto update(UUID id, RiscoProjetoRequestDto dto);

    void delete(UUID id);
}