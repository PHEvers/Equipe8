package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.TarefaRequestDto;
import com.novacode.gmud.dto.response.TarefaResponseDto;

public interface TarefaService {

    Page<TarefaResponseDto> findAll(Pageable pageable);

    Page<TarefaResponseDto> findAll(
            Pageable pageable,
            UUID projetoId,
            UUID epicoId,
            UUID sprintId,
            UUID integracaoId,
            String codigo,
            String titulo,
            String status,
            String tipo,
            String prioridade,
            Boolean bloqueada);

    TarefaResponseDto findById(UUID id);

    TarefaResponseDto create(TarefaRequestDto dto);

    TarefaResponseDto update(UUID id, TarefaRequestDto dto);

    void delete(UUID id);
}