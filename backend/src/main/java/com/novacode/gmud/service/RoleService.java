package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.RoleRequestDto;
import com.novacode.gmud.dto.response.RoleResponseDto;

public interface RoleService {

    Page<RoleResponseDto> findAll(Pageable pageable);

    Page<RoleResponseDto> findAll(
            Pageable pageable, String roleName, String description, Boolean enabled);

    RoleResponseDto findById(UUID id);

    RoleResponseDto create(RoleRequestDto dto);

    RoleResponseDto update(UUID id, RoleRequestDto dto);

    void delete(UUID id);
}