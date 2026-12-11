package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.EquipeRequestDto;
import com.novacode.gmud.dto.response.EquipeResponseDto;

public interface EquipeService {

    Page<EquipeResponseDto> findAll(Pageable pageable);

    Page<EquipeResponseDto> findAll(
            Pageable pageable, UUID unidadeNegocioId, String codigo, String nome, Boolean ativo);

    EquipeResponseDto findById(UUID id);

    EquipeResponseDto create(EquipeRequestDto dto);

    EquipeResponseDto update(UUID id, EquipeRequestDto dto);

    void delete(UUID id);
}