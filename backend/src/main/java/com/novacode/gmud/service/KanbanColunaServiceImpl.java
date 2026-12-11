package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.KanbanColunaRequestDto;
import com.novacode.gmud.dto.response.KanbanColunaResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.KanbanColunaMapper;
import com.novacode.gmud.model.KanbanColuna;
import com.novacode.gmud.repository.KanbanColunaRepository;

@Service
@Transactional
public class KanbanColunaServiceImpl implements KanbanColunaService {

    private final KanbanColunaRepository kanbanColunaRepository;
    private final KanbanColunaMapper kanbanColunaMapper;

    public KanbanColunaServiceImpl(
            KanbanColunaRepository kanbanColunaRepository,
            KanbanColunaMapper kanbanColunaMapper) {
        this.kanbanColunaRepository = kanbanColunaRepository;
        this.kanbanColunaMapper = kanbanColunaMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanColunaResponseDto> findAll(Pageable pageable) {
        return kanbanColunaRepository.findAll(pageable).map(kanbanColunaMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanColunaResponseDto> findAll(
            Pageable pageable,
            UUID boardId,
            String codigo,
            String nome,
            String categoria,
            String tipoColuna,
            Boolean ativo) {
        PredicateSpecification<KanbanColuna> filtros = PredicateSpecification.unrestricted();

        if (boardId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("board").get("id"), boardId));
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
        if (categoria != null && !categoria.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("categoria"), categoria.trim().toUpperCase()));
        }
        if (tipoColuna != null && !tipoColuna.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tipoColuna"), tipoColuna.trim().toUpperCase()));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return kanbanColunaRepository.findBy(filtros, query -> query.page(pageable))
                .map(kanbanColunaMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public KanbanColunaResponseDto findById(UUID id) {
        return kanbanColunaMapper.toResponse(findEntityById(id));
    }

    @Override
    public KanbanColunaResponseDto create(KanbanColunaRequestDto dto) {
        KanbanColuna entity = kanbanColunaMapper.toModel(dto);
        return kanbanColunaMapper.toResponse(kanbanColunaRepository.save(entity));
    }

    @Override
    public KanbanColunaResponseDto update(UUID id, KanbanColunaRequestDto dto) {
        KanbanColuna entity = findEntityById(id);
        kanbanColunaMapper.updateModel(dto, entity);
        return kanbanColunaMapper.toResponse(kanbanColunaRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        kanbanColunaRepository.delete(findEntityById(id));
    }

    private KanbanColuna findEntityById(UUID id) {
        return kanbanColunaRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("kanbanColuna.notfound", id));
    }
}