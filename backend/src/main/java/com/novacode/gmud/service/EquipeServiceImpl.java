package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.EquipeRequestDto;
import com.novacode.gmud.dto.response.EquipeResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.EquipeMapper;
import com.novacode.gmud.model.Equipe;
import com.novacode.gmud.repository.EquipeRepository;

@Service
@Transactional
public class EquipeServiceImpl implements EquipeService {

    private final EquipeRepository equipeRepository;
    private final EquipeMapper equipeMapper;

    public EquipeServiceImpl(EquipeRepository equipeRepository, EquipeMapper equipeMapper) {
        this.equipeRepository = equipeRepository;
        this.equipeMapper = equipeMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EquipeResponseDto> findAll(Pageable pageable) {
        return equipeRepository.findAll(pageable).map(equipeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EquipeResponseDto> findAll(
            Pageable pageable, UUID unidadeNegocioId, String codigo, String nome, Boolean ativo) {
        PredicateSpecification<Equipe> filtros = PredicateSpecification.unrestricted();

        if (unidadeNegocioId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("unidadeNegocio").get("id"), unidadeNegocioId));
        }
        if (codigo != null && !codigo.isBlank()) {
            String filtro = "%" + codigo.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("codigo")), filtro));
        }
        if (nome != null && !nome.isBlank()) {
            String filtro = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nome")), filtro));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return equipeRepository.findBy(filtros, query -> query.page(pageable))
                .map(equipeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public EquipeResponseDto findById(UUID id) {
        return equipeMapper.toResponse(findEntityById(id));
    }

    @Override
    public EquipeResponseDto create(EquipeRequestDto dto) {
        Equipe entity = equipeMapper.toModel(dto);
        return equipeMapper.toResponse(equipeRepository.save(entity));
    }

    @Override
    public EquipeResponseDto update(UUID id, EquipeRequestDto dto) {
        Equipe entity = findEntityById(id);
        equipeMapper.updateModel(dto, entity);
        return equipeMapper.toResponse(equipeRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        equipeRepository.delete(findEntityById(id));
    }

    private Equipe findEntityById(UUID id) {
        return equipeRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("equipe.notfound", id));
    }
}