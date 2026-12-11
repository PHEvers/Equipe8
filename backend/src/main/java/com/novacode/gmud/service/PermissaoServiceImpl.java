package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.PermissaoRequestDto;
import com.novacode.gmud.dto.response.PermissaoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.PermissaoMapper;
import com.novacode.gmud.model.Permissao;
import com.novacode.gmud.repository.PermissaoRepository;

@Service
@Transactional
public class PermissaoServiceImpl implements PermissaoService {

    private final PermissaoRepository permissaoRepository;
    private final PermissaoMapper permissaoMapper;

    public PermissaoServiceImpl(
            PermissaoRepository permissaoRepository, PermissaoMapper permissaoMapper) {
        this.permissaoRepository = permissaoRepository;
        this.permissaoMapper = permissaoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PermissaoResponseDto> findAll(Pageable pageable) {
        return permissaoRepository.findAll(pageable).map(permissaoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PermissaoResponseDto> findAll(
            Pageable pageable, String codigo, String descricao, Boolean enabled) {
        PredicateSpecification<Permissao> filtros = PredicateSpecification.unrestricted();

        if (codigo != null && !codigo.isBlank()) {
            String filtro = "%" + codigo.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("codigo")), filtro));
        }
        if (descricao != null && !descricao.isBlank()) {
            String filtro = "%" + descricao.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("descricao")), filtro));
        }
        if (enabled != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("enabled"), enabled));
        }

        return permissaoRepository.findBy(filtros, query -> query.page(pageable))
                .map(permissaoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PermissaoResponseDto findById(UUID id) {
        return permissaoMapper.toResponse(findEntityById(id));
    }

    @Override
    public PermissaoResponseDto create(PermissaoRequestDto dto) {
        Permissao entity = permissaoMapper.toModel(dto);
        return permissaoMapper.toResponse(permissaoRepository.save(entity));
    }

    @Override
    public PermissaoResponseDto update(UUID id, PermissaoRequestDto dto) {
        Permissao entity = findEntityById(id);
        permissaoMapper.updateModel(dto, entity);
        return permissaoMapper.toResponse(permissaoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        permissaoRepository.delete(findEntityById(id));
    }

    private Permissao findEntityById(UUID id) {
        return permissaoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("permissao.notfound", id));
    }
}