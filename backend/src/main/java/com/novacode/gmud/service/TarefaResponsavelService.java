package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.TarefaResponsavelRequestDto;
import com.novacode.gmud.dto.response.TarefaResponsavelResponseDto;

public interface TarefaResponsavelService {

    Page<TarefaResponsavelResponseDto> findAll(Pageable pageable);

    Page<TarefaResponsavelResponseDto> findAll(
            Pageable pageable,
            UUID tarefaId,
            UUID userId,
            String papelTarefa,
            Boolean responsavelPrincipal);

    TarefaResponsavelResponseDto findById(UUID id);

    TarefaResponsavelResponseDto create(TarefaResponsavelRequestDto dto);

    TarefaResponsavelResponseDto update(UUID id, TarefaResponsavelRequestDto dto);

    void delete(UUID id);
}