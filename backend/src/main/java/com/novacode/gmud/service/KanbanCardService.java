package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.KanbanCardRequestDto;
import com.novacode.gmud.dto.response.KanbanCardResponseDto;

public interface KanbanCardService {

    Page<KanbanCardResponseDto> findAll(Pageable pageable);

    Page<KanbanCardResponseDto> findAll(
            Pageable pageable, UUID boardId, UUID colunaId, UUID tarefaId);

    KanbanCardResponseDto findById(UUID id);

    KanbanCardResponseDto create(KanbanCardRequestDto dto);

    KanbanCardResponseDto update(UUID id, KanbanCardRequestDto dto);

    void delete(UUID id);
}