package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.KanbanCardLabelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelResponseDto;

public interface KanbanCardLabelService {

    Page<KanbanCardLabelResponseDto> findAll(Pageable pageable);

    Page<KanbanCardLabelResponseDto> findAll(Pageable pageable, UUID boardId, String nome);

    KanbanCardLabelResponseDto findById(UUID id);

    KanbanCardLabelResponseDto create(KanbanCardLabelRequestDto dto);

    KanbanCardLabelResponseDto update(UUID id, KanbanCardLabelRequestDto dto);

    void delete(UUID id);
}