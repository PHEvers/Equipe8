package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.UnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UnidadeNegocioResponseDto;

public interface UnidadeNegocioService {

    Page<UnidadeNegocioResponseDto> findAll(Pageable pageable);

    Page<UnidadeNegocioResponseDto> findAll(
            Pageable pageable, String codigo, String nome, String cidadeUf, Boolean ativo);

    UnidadeNegocioResponseDto findById(UUID id);

    UnidadeNegocioResponseDto create(UnidadeNegocioRequestDto dto);

    UnidadeNegocioResponseDto update(UUID id, UnidadeNegocioRequestDto dto);

    void delete(UUID id);
}