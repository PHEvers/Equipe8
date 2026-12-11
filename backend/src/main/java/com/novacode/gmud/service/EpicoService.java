package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.EpicoRequestDto;
import com.novacode.gmud.dto.response.EpicoResponseDto;

public interface EpicoService {

    Page<EpicoResponseDto> findAll(Pageable pageable);

    Page<EpicoResponseDto> findAll(
            Pageable pageable, UUID projetoId, String codigo, String nome, Boolean ativo);

    EpicoResponseDto findById(UUID id);

    EpicoResponseDto create(EpicoRequestDto dto);

    EpicoResponseDto update(UUID id, EpicoRequestDto dto);

    void delete(UUID id);
}