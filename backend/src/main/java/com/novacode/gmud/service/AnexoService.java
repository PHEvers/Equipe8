package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.AnexoRequestDto;
import com.novacode.gmud.dto.response.AnexoResponseDto;

public interface AnexoService {

    Page<AnexoResponseDto> findAll(Pageable pageable);

    Page<AnexoResponseDto> findAll(
            Pageable pageable,
            UUID tarefaId,
            UUID kanbanCardId,
            UUID timesheetItemId,
            UUID enviadoPorId,
            String categoria,
            String nomeArquivo);

    AnexoResponseDto findById(UUID id);

    AnexoResponseDto create(AnexoRequestDto dto);

    AnexoResponseDto update(UUID id, AnexoRequestDto dto);

    void delete(UUID id);
}