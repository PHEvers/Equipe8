package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.RolePermissaoRequestDto;
import com.novacode.gmud.dto.response.RolePermissaoResponseDto;
import com.novacode.gmud.model.RolePermissao.RolePermissaoId;

public interface RolePermissaoService {

    Page<RolePermissaoResponseDto> findAll(Pageable pageable);

    Page<RolePermissaoResponseDto> findAll(Pageable pageable, UUID roleId, UUID permissaoId);

    RolePermissaoResponseDto findById(RolePermissaoId id);

    RolePermissaoResponseDto create(RolePermissaoRequestDto dto);

    RolePermissaoResponseDto update(RolePermissaoId id, RolePermissaoRequestDto dto);

    void delete(RolePermissaoId id);
}