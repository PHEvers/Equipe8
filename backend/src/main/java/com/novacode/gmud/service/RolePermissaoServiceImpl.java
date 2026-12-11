package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.RolePermissaoRequestDto;
import com.novacode.gmud.dto.response.RolePermissaoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.RolePermissaoMapper;
import com.novacode.gmud.model.RolePermissao;
import com.novacode.gmud.model.RolePermissao.RolePermissaoId;
import com.novacode.gmud.repository.RolePermissaoRepository;

@Service
@Transactional
public class RolePermissaoServiceImpl implements RolePermissaoService {

    private final RolePermissaoRepository rolePermissaoRepository;
    private final RolePermissaoMapper rolePermissaoMapper;

    public RolePermissaoServiceImpl(
            RolePermissaoRepository rolePermissaoRepository,
            RolePermissaoMapper rolePermissaoMapper) {
        this.rolePermissaoRepository = rolePermissaoRepository;
        this.rolePermissaoMapper = rolePermissaoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RolePermissaoResponseDto> findAll(Pageable pageable) {
        return rolePermissaoRepository.findAll(pageable).map(rolePermissaoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RolePermissaoResponseDto> findAll(Pageable pageable, UUID roleId, UUID permissaoId) {
        PredicateSpecification<RolePermissao> filtros = PredicateSpecification.unrestricted();

        if (roleId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("id").get("roleId"), roleId));
        }
        if (permissaoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("id").get("permissaoId"), permissaoId));
        }

        return rolePermissaoRepository.findBy(filtros, query -> query.page(pageable))
                .map(rolePermissaoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public RolePermissaoResponseDto findById(RolePermissaoId id) {
        return rolePermissaoMapper.toResponse(findEntityById(id));
    }

    @Override
    public RolePermissaoResponseDto create(RolePermissaoRequestDto dto) {
        RolePermissao entity = rolePermissaoMapper.toModel(dto);
        return rolePermissaoMapper.toResponse(rolePermissaoRepository.save(entity));
    }

    @Override
    public RolePermissaoResponseDto update(RolePermissaoId id, RolePermissaoRequestDto dto) {
        RolePermissao entity = findEntityById(id);
        rolePermissaoMapper.updateModel(dto, entity);
        return rolePermissaoMapper.toResponse(rolePermissaoRepository.save(entity));
    }

    @Override
    public void delete(RolePermissaoId id) {
        rolePermissaoRepository.delete(findEntityById(id));
    }

    private RolePermissao findEntityById(RolePermissaoId id) {
        return rolePermissaoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("rolePermissao.notfound", id));
    }
}