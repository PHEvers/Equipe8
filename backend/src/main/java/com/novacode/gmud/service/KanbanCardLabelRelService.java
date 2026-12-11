package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.KanbanCardLabelRelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelRelResponseDto;

public interface KanbanCardLabelRelService {

    Page<KanbanCardLabelRelResponseDto> findAll(Pageable pageable);

    Page<KanbanCardLabelRelResponseDto> findAll(Pageable pageable, UUID cardId, UUID labelId);

    KanbanCardLabelRelResponseDto findById(UUID id);

    KanbanCardLabelRelResponseDto create(KanbanCardLabelRelRequestDto dto);

    KanbanCardLabelRelResponseDto update(UUID id, KanbanCardLabelRelRequestDto dto);

    void delete(UUID id);
}