package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.KanbanColunaRequestDto;
import com.novacode.gmud.dto.response.KanbanColunaResponseDto;

public interface KanbanColunaService {

    Page<KanbanColunaResponseDto> findAll(Pageable pageable);

    Page<KanbanColunaResponseDto> findAll(
            Pageable pageable,
            UUID boardId,
            String codigo,
            String nome,
            String categoria,
            String tipoColuna,
            Boolean ativo);

    KanbanColunaResponseDto findById(UUID id);

    KanbanColunaResponseDto create(KanbanColunaRequestDto dto);

    KanbanColunaResponseDto update(UUID id, KanbanColunaRequestDto dto);

    void delete(UUID id);
}