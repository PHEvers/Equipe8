package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.RoleRequestDto;
import com.novacode.gmud.dto.response.RoleResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.RoleMapper;
import com.novacode.gmud.model.Role;
import com.novacode.gmud.repository.RoleRepository;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    public RoleServiceImpl(RoleRepository roleRepository, RoleMapper roleMapper) {
        this.roleRepository = roleRepository;
        this.roleMapper = roleMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RoleResponseDto> findAll(Pageable pageable) {
        return roleRepository.findAll(pageable).map(roleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RoleResponseDto> findAll(
            Pageable pageable, String roleName, String description, Boolean enabled) {
        PredicateSpecification<Role> filtros = PredicateSpecification.unrestricted();

        if (roleName != null && !roleName.isBlank()) {
            String filtro = "%" + roleName.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("roleName")), filtro));
        }
        if (description != null && !description.isBlank()) {
            String filtro = "%" + description.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("description")), filtro));
        }
        if (enabled != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("enabled"), enabled));
        }

        return roleRepository.findBy(filtros, query -> query.page(pageable))
                .map(roleMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponseDto findById(UUID id) {
        return roleMapper.toResponse(findEntityById(id));
    }

    @Override
    public RoleResponseDto create(RoleRequestDto dto) {
        Role entity = roleMapper.toModel(dto);
        return roleMapper.toResponse(roleRepository.save(entity));
    }

    @Override
    public RoleResponseDto update(UUID id, RoleRequestDto dto) {
        Role entity = findEntityById(id);
        roleMapper.updateModel(dto, entity);
        return roleMapper.toResponse(roleRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        roleRepository.delete(findEntityById(id));
    }

    private Role findEntityById(UUID id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("role.notfound", id));
    }
}