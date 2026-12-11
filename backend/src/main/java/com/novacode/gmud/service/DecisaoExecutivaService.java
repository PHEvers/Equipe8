package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.DecisaoExecutivaRequestDto;
import com.novacode.gmud.dto.response.DecisaoExecutivaResponseDto;

public interface DecisaoExecutivaService {

    Page<DecisaoExecutivaResponseDto> findAll(Pageable pageable);

    Page<DecisaoExecutivaResponseDto> findAll(
            Pageable pageable,
            UUID unidadeNegocioId,
            UUID projetoId,
            UUID sobreposicaoId,
            UUID riscoId,
            UUID decididoPorId,
            String tipoDecisao,
            Boolean unidadesNotificadas);

    DecisaoExecutivaResponseDto findById(UUID id);

    DecisaoExecutivaResponseDto create(DecisaoExecutivaRequestDto dto);

    DecisaoExecutivaResponseDto update(UUID id, DecisaoExecutivaRequestDto dto);

    void delete(UUID id);
}