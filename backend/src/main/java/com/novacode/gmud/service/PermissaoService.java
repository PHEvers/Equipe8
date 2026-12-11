package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.PermissaoRequestDto;
import com.novacode.gmud.dto.response.PermissaoResponseDto;

public interface PermissaoService {

    Page<PermissaoResponseDto> findAll(Pageable pageable);

    Page<PermissaoResponseDto> findAll(
            Pageable pageable, String codigo, String descricao, Boolean enabled);

    PermissaoResponseDto findById(UUID id);

    PermissaoResponseDto create(PermissaoRequestDto dto);

    PermissaoResponseDto update(UUID id, PermissaoRequestDto dto);

    void delete(UUID id);
}