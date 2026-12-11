package com.novacode.gmud.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.EquipeMembroRequestDto;
import com.novacode.gmud.dto.response.EquipeMembroResponseDto;

public interface EquipeMembroService {

    Page<EquipeMembroResponseDto> findAll(Pageable pageable);

    Page<EquipeMembroResponseDto> findAll(
            Pageable pageable, UUID equipeId, UUID userId, LocalDate dataEntradaApos, Boolean ativo);

    EquipeMembroResponseDto findById(UUID id);

    EquipeMembroResponseDto create(EquipeMembroRequestDto dto);

    EquipeMembroResponseDto update(UUID id, EquipeMembroRequestDto dto);

    void delete(UUID id);
}