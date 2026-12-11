package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.SprintRequestDto;
import com.novacode.gmud.dto.response.SprintResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.SprintMapper;
import com.novacode.gmud.model.Sprint;
import com.novacode.gmud.repository.SprintRepository;

@Service
@Transactional
public class SprintServiceImpl implements SprintService {

    private final SprintRepository sprintRepository;
    private final SprintMapper sprintMapper;

    public SprintServiceImpl(SprintRepository sprintRepository, SprintMapper sprintMapper) {
        this.sprintRepository = sprintRepository;
        this.sprintMapper = sprintMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SprintResponseDto> findAll(Pageable pageable) {
        return sprintRepository.findAll(pageable).map(sprintMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SprintResponseDto> findAll(
            Pageable pageable, UUID unidadeNegocioId, UUID equipeId, String nome, String status) {
        PredicateSpecification<Sprint> filtros = PredicateSpecification.unrestricted();

        if (unidadeNegocioId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("unidadeNegocio").get("id"), unidadeNegocioId));
        }
        if (equipeId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("equipe").get("id"), equipeId));
        }
        if (nome != null && !nome.isBlank()) {
            String filtro = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nome")), filtro));
        }
        if (status != null && !status.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("status"), status.trim().toUpperCase()));
        }

        return sprintRepository.findBy(filtros, query -> query.page(pageable))
                .map(sprintMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public SprintResponseDto findById(UUID id) {
        return sprintMapper.toResponse(findEntityById(id));
    }

    @Override
    public SprintResponseDto create(SprintRequestDto dto) {
        Sprint entity = sprintMapper.toModel(dto);
        return sprintMapper.toResponse(sprintRepository.save(entity));
    }

    @Override
    public SprintResponseDto update(UUID id, SprintRequestDto dto) {
        Sprint entity = findEntityById(id);
        sprintMapper.updateModel(dto, entity);
        return sprintMapper.toResponse(sprintRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        sprintRepository.delete(findEntityById(id));
    }

    private Sprint findEntityById(UUID id) {
        return sprintRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("sprint.notfound", id));
    }
}