package com.novacode.gmud.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.ContratoRequestDto;
import com.novacode.gmud.dto.response.ContratoResponseDto;

public interface ContratoService {

    Page<ContratoResponseDto> findAll(Pageable pageable);

    Page<ContratoResponseDto> findAll(
            Pageable pageable,
            UUID clienteId,
            String codigo,
            String nome,
            String modeloCobranca,
            String moeda,
            LocalDate dataInicioApos,
            Boolean ativo);

    ContratoResponseDto findById(UUID id);

    ContratoResponseDto create(ContratoRequestDto dto);

    ContratoResponseDto update(UUID id, ContratoRequestDto dto);

    void delete(UUID id);
}