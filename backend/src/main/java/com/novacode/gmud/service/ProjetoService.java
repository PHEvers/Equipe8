package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.ProjetoRequestDto;
import com.novacode.gmud.dto.response.ProjetoResponseDto;

public interface ProjetoService {

    Page<ProjetoResponseDto> findAll(Pageable pageable);

    Page<ProjetoResponseDto> findAll(
            Pageable pageable,
            UUID unidadeNegocioId,
            UUID equipeId,
            UUID clienteId,
            UUID contratoId,
            UUID gestorId,
            String codigo,
            String nome,
            String status,
            String prioridade,
            Boolean emRisco,
            Boolean ativo);

    ProjetoResponseDto findById(UUID id);

    ProjetoResponseDto create(ProjetoRequestDto dto);

    ProjetoResponseDto update(UUID id, ProjetoRequestDto dto);

    void delete(UUID id);
}