package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.UserRoleRequestDto;
import com.novacode.gmud.dto.response.UserRoleResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.UserRoleMapper;
import com.novacode.gmud.model.UserRole;
import com.novacode.gmud.model.UserRole.UserRoleId;
import com.novacode.gmud.repository.UserRoleRepository;

@Service
@Transactional
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRoleRepository userRoleRepository;
    private final UserRoleMapper userRoleMapper;

    public UserRoleServiceImpl(
            UserRoleRepository userRoleRepository, UserRoleMapper userRoleMapper) {
        this.userRoleRepository = userRoleRepository;
        this.userRoleMapper = userRoleMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserRoleResponseDto> findAll(Pageable pageable) {
        return userRoleRepository.findAll(pageable).map(userRoleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserRoleResponseDto> findAll(Pageable pageable, UUID userId, UUID roleId) {
        PredicateSpecification<UserRole> filtros = PredicateSpecification.unrestricted();

        if (userId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("id").get("userId"), userId));
        }
        if (roleId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("id").get("roleId"), roleId));
        }

        return userRoleRepository.findBy(filtros, query -> query.page(pageable))
                .map(userRoleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserRoleResponseDto findById(UserRoleId id) {
        return userRoleMapper.toResponse(findEntityById(id));
    }

    @Override
    public UserRoleResponseDto create(UserRoleRequestDto dto) {
        UserRole entity = userRoleMapper.toModel(dto);
        return userRoleMapper.toResponse(userRoleRepository.save(entity));
    }

    @Override
    public UserRoleResponseDto update(UserRoleId id, UserRoleRequestDto dto) {
        UserRole entity = findEntityById(id);
        userRoleMapper.updateModel(dto, entity);
        return userRoleMapper.toResponse(userRoleRepository.save(entity));
    }

    @Override
    public void delete(UserRoleId id) {
        userRoleRepository.delete(findEntityById(id));
    }

    private UserRole findEntityById(UserRoleId id) {
        return userRoleRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("userRole.notfound", id));
    }
}