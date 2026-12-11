package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.SobreposicaoEscopoRequestDto;
import com.novacode.gmud.dto.response.SobreposicaoEscopoResponseDto;

public interface SobreposicaoEscopoService {

    Page<SobreposicaoEscopoResponseDto> findAll(Pageable pageable);

    Page<SobreposicaoEscopoResponseDto> findAll(
            Pageable pageable, UUID projetoOrigemId, UUID projetoDestinoId, String status);

    SobreposicaoEscopoResponseDto findById(UUID id);

    SobreposicaoEscopoResponseDto create(SobreposicaoEscopoRequestDto dto);

    SobreposicaoEscopoResponseDto update(UUID id, SobreposicaoEscopoRequestDto dto);

    void delete(UUID id);
}