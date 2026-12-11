package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.TarefaResponsavelRequestDto;
import com.novacode.gmud.dto.response.TarefaResponsavelResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.TarefaResponsavelMapper;
import com.novacode.gmud.model.TarefaResponsavel;
import com.novacode.gmud.repository.TarefaResponsavelRepository;

@Service
@Transactional
public class TarefaResponsavelServiceImpl implements TarefaResponsavelService {

    private final TarefaResponsavelRepository tarefaResponsavelRepository;
    private final TarefaResponsavelMapper tarefaResponsavelMapper;

    public TarefaResponsavelServiceImpl(
            TarefaResponsavelRepository tarefaResponsavelRepository,
            TarefaResponsavelMapper tarefaResponsavelMapper) {
        this.tarefaResponsavelRepository = tarefaResponsavelRepository;
        this.tarefaResponsavelMapper = tarefaResponsavelMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TarefaResponsavelResponseDto> findAll(Pageable pageable) {
        return tarefaResponsavelRepository.findAll(pageable)
                .map(tarefaResponsavelMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TarefaResponsavelResponseDto> findAll(
            Pageable pageable,
            UUID tarefaId,
            UUID userId,
            String papelTarefa,
            Boolean responsavelPrincipal) {
        PredicateSpecification<TarefaResponsavel> filtros = PredicateSpecification.unrestricted();

        if (tarefaId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tarefa").get("id"), tarefaId));
        }
        if (userId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("user").get("id"), userId));
        }
        if (papelTarefa != null && !papelTarefa.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("papelTarefa"), papelTarefa.trim().toUpperCase()));
        }
        if (responsavelPrincipal != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("responsavelPrincipal"), responsavelPrincipal));
        }

        return tarefaResponsavelRepository.findBy(filtros, query -> query.page(pageable))
                .map(tarefaResponsavelMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TarefaResponsavelResponseDto findById(UUID id) {
        return tarefaResponsavelMapper.toResponse(findEntityById(id));
    }

    @Override
    public TarefaResponsavelResponseDto create(TarefaResponsavelRequestDto dto) {
        TarefaResponsavel entity = tarefaResponsavelMapper.toModel(dto);
        return tarefaResponsavelMapper.toResponse(tarefaResponsavelRepository.save(entity));
    }

    @Override
    public TarefaResponsavelResponseDto update(UUID id, TarefaResponsavelRequestDto dto) {
        TarefaResponsavel entity = findEntityById(id);
        tarefaResponsavelMapper.updateModel(dto, entity);
        return tarefaResponsavelMapper.toResponse(tarefaResponsavelRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        tarefaResponsavelRepository.delete(findEntityById(id));
    }

    private TarefaResponsavel findEntityById(UUID id) {
        return tarefaResponsavelRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("tarefaResponsavel.notfound", id));
    }
}