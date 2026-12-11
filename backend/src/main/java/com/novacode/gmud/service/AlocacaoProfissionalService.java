package com.novacode.gmud.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.AlocacaoProfissionalRequestDto;
import com.novacode.gmud.dto.response.AlocacaoProfissionalResponseDto;

public interface AlocacaoProfissionalService {

    Page<AlocacaoProfissionalResponseDto> findAll(Pageable pageable);

    Page<AlocacaoProfissionalResponseDto> findAll(
            Pageable pageable,
            UUID userId,
            UUID contratoId,
            UUID projetoId,
            LocalDate dataInicioApos,
            Boolean faturavel,
            Boolean ativo);

    AlocacaoProfissionalResponseDto findById(UUID id);

    AlocacaoProfissionalResponseDto create(AlocacaoProfissionalRequestDto dto);

    AlocacaoProfissionalResponseDto update(UUID id, AlocacaoProfissionalRequestDto dto);

    void delete(UUID id);
}