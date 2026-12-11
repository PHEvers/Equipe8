package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.UserUnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UserUnidadeNegocioResponseDto;
import com.novacode.gmud.model.UserUnidadeNegocio.UserUnidadeNegocioId;

public interface UserUnidadeNegocioService {

    Page<UserUnidadeNegocioResponseDto> findAll(Pageable pageable);

    Page<UserUnidadeNegocioResponseDto> findAll(
            Pageable pageable, UUID userId, UUID unidadeNegocioId, Boolean gestorUnidade);

    UserUnidadeNegocioResponseDto findById(UserUnidadeNegocioId id);

    UserUnidadeNegocioResponseDto create(UserUnidadeNegocioRequestDto dto);

    UserUnidadeNegocioResponseDto update(UserUnidadeNegocioId id, UserUnidadeNegocioRequestDto dto);

    void delete(UserUnidadeNegocioId id);
}