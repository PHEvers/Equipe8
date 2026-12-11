package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.UserRoleRequestDto;
import com.novacode.gmud.dto.response.UserRoleResponseDto;
import com.novacode.gmud.model.UserRole.UserRoleId;

public interface UserRoleService {

    Page<UserRoleResponseDto> findAll(Pageable pageable);

    Page<UserRoleResponseDto> findAll(Pageable pageable, UUID userId, UUID roleId);

    UserRoleResponseDto findById(UserRoleId id);

    UserRoleResponseDto create(UserRoleRequestDto dto);

    UserRoleResponseDto update(UserRoleId id, UserRoleRequestDto dto);

    void delete(UserRoleId id);
}