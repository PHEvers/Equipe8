package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.RegistroExternoRequestDto;
import com.novacode.gmud.dto.response.RegistroExternoResponseDto;

public interface RegistroExternoService {

    Page<RegistroExternoResponseDto> findAll(Pageable pageable);

    Page<RegistroExternoResponseDto> findAll(
            Pageable pageable,
            UUID integracaoId,
            UUID tarefaId,
            String tipoRegistro,
            String identificadorExterno);

    RegistroExternoResponseDto findById(UUID id);

    RegistroExternoResponseDto create(RegistroExternoRequestDto dto);

    RegistroExternoResponseDto update(UUID id, RegistroExternoRequestDto dto);

    void delete(UUID id);
}