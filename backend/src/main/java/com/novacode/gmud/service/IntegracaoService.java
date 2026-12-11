package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.IntegracaoRequestDto;
import com.novacode.gmud.dto.response.IntegracaoResponseDto;

public interface IntegracaoService {

    Page<IntegracaoResponseDto> findAll(Pageable pageable);

    Page<IntegracaoResponseDto> findAll(
            Pageable pageable,
            UUID unidadeNegocioId,
            UUID equipeId,
            String nome,
            String tipo,
            String sistema,
            Boolean ativo);

    IntegracaoResponseDto findById(UUID id);

    IntegracaoResponseDto create(IntegracaoRequestDto dto);

    IntegracaoResponseDto update(UUID id, IntegracaoRequestDto dto);

    void delete(UUID id);
}