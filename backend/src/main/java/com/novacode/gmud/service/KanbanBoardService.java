package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.KanbanBoardRequestDto;
import com.novacode.gmud.dto.response.KanbanBoardResponseDto;

public interface KanbanBoardService {

    Page<KanbanBoardResponseDto> findAll(Pageable pageable);

    Page<KanbanBoardResponseDto> findAll(
            Pageable pageable,
            UUID unidadeNegocioId,
            UUID equipeId,
            UUID projetoId,
            String codigo,
            String nome,
            String tipo,
            Boolean ativo);

    KanbanBoardResponseDto findById(UUID id);

    KanbanBoardResponseDto create(KanbanBoardRequestDto dto);

    KanbanBoardResponseDto update(UUID id, KanbanBoardRequestDto dto);

    void delete(UUID id);
}