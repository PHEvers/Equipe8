package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.SincronizacaoRequestDto;
import com.novacode.gmud.dto.response.SincronizacaoResponseDto;

public interface SincronizacaoService {

    Page<SincronizacaoResponseDto> findAll(Pageable pageable);

    Page<SincronizacaoResponseDto> findAll(
            Pageable pageable, UUID integracaoId, String status, Boolean comErros);

    SincronizacaoResponseDto findById(UUID id);

    SincronizacaoResponseDto create(SincronizacaoRequestDto dto);

    SincronizacaoResponseDto update(UUID id, SincronizacaoRequestDto dto);

    void delete(UUID id);
}