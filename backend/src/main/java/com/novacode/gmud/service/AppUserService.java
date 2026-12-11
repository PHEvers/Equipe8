package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.AppUserRequestDto;
import com.novacode.gmud.dto.response.AppUserResponseDto;

public interface AppUserService {

    Page<AppUserResponseDto> findAll(Pageable pageable);

    Page<AppUserResponseDto> findAll(
            Pageable pageable,
            String username,
            String email,
            String fullName,
            String cargoFuncao,
            UUID gestorId,
            Boolean enabled,
            Boolean mfaEnabled);

    AppUserResponseDto findById(UUID id);

    AppUserResponseDto create(AppUserRequestDto dto);

    AppUserResponseDto update(UUID id, AppUserRequestDto dto);

    void delete(UUID id);
}