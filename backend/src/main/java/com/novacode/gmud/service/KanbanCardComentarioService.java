package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.KanbanCardComentarioRequestDto;
import com.novacode.gmud.dto.response.KanbanCardComentarioResponseDto;

public interface KanbanCardComentarioService {

    Page<KanbanCardComentarioResponseDto> findAll(Pageable pageable);

    Page<KanbanCardComentarioResponseDto> findAll(
            Pageable pageable, UUID cardId, UUID userId, String comentario);

    KanbanCardComentarioResponseDto findById(UUID id);

    KanbanCardComentarioResponseDto create(KanbanCardComentarioRequestDto dto);

    KanbanCardComentarioResponseDto update(UUID id, KanbanCardComentarioRequestDto dto);

    void delete(UUID id);
}