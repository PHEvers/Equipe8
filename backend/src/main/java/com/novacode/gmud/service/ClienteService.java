package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.ClienteRequestDto;
import com.novacode.gmud.dto.response.ClienteResponseDto;

public interface ClienteService {

    Page<ClienteResponseDto> findAll(Pageable pageable);

    Page<ClienteResponseDto> findAll(
            Pageable pageable,
            String codigo,
            String nome,
            String segmento,
            String documento,
            UUID responsavelContaId,
            Boolean ativo);

    ClienteResponseDto findById(UUID id);

    ClienteResponseDto create(ClienteRequestDto dto);

    ClienteResponseDto update(UUID id, ClienteRequestDto dto);

    void delete(UUID id);
}