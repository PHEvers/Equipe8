package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.KanbanCardHistoricoRequestDto;
import com.novacode.gmud.dto.response.KanbanCardHistoricoResponseDto;

public interface KanbanCardHistoricoService {

    Page<KanbanCardHistoricoResponseDto> findAll(Pageable pageable);

    Page<KanbanCardHistoricoResponseDto> findAll(
            Pageable pageable,
            UUID cardId,
            UUID colunaOrigemId,
            UUID colunaDestinoId,
            UUID usuarioId);

    KanbanCardHistoricoResponseDto findById(UUID id);

    KanbanCardHistoricoResponseDto create(KanbanCardHistoricoRequestDto dto);

    KanbanCardHistoricoResponseDto update(UUID id, KanbanCardHistoricoRequestDto dto);

    void delete(UUID id);
}