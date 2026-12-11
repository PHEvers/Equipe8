package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.TarefaRequestDto;
import com.novacode.gmud.dto.response.TarefaResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.TarefaMapper;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.repository.TarefaRepository;

@Service
@Transactional
public class TarefaServiceImpl implements TarefaService {

    private final TarefaRepository tarefaRepository;
    private final TarefaMapper tarefaMapper;

    public TarefaServiceImpl(TarefaRepository tarefaRepository, TarefaMapper tarefaMapper) {
        this.tarefaRepository = tarefaRepository;
        this.tarefaMapper = tarefaMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TarefaResponseDto> findAll(Pageable pageable) {
        return tarefaRepository.findAll(pageable).map(tarefaMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TarefaResponseDto> findAll(
            Pageable pageable,
            UUID projetoId,
            UUID epicoId,
            UUID sprintId,
            UUID integracaoId,
            String codigo,
            String titulo,
            String status,
            String tipo,
            String prioridade,
            Boolean bloqueada) {
        PredicateSpecification<Tarefa> filtros = PredicateSpecification.unrestricted();

        if (projetoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("projeto").get("id"), projetoId));
        }
        if (epicoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("epico").get("id"), epicoId));
        }
        if (sprintId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("sprint").get("id"), sprintId));
        }
        if (integracaoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("integracao").get("id"), integracaoId));
        }
        if (codigo != null && !codigo.isBlank()) {
            String filtro = "%" + codigo.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("codigo")), filtro));
        }
        if (titulo != null && !titulo.isBlank()) {
            String filtro = "%" + titulo.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("titulo")), filtro));
        }
        if (status != null && !status.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("status"), status.trim().toUpperCase()));
        }
        if (tipo != null && !tipo.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tipo"), tipo.trim().toUpperCase()));
        }
        if (prioridade != null && !prioridade.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("prioridade"), prioridade.trim().toUpperCase()));
        }
        if (bloqueada != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("bloqueada"), bloqueada));
        }

        return tarefaRepository.findBy(filtros, query -> query.page(pageable))
                .map(tarefaMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TarefaResponseDto findById(UUID id) {
        return tarefaMapper.toResponse(findEntityById(id));
    }

    @Override
    public TarefaResponseDto create(TarefaRequestDto dto) {
        Tarefa entity = tarefaMapper.toModel(dto);
        validateRegrasTarefa(entity);
        return tarefaMapper.toResponse(tarefaRepository.save(entity));
    }

    @Override
    public TarefaResponseDto update(UUID id, TarefaRequestDto dto) {
        Tarefa entity = findEntityById(id);
        tarefaMapper.updateModel(dto, entity);
        validateRegrasTarefa(entity);
        return tarefaMapper.toResponse(tarefaRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        tarefaRepository.delete(findEntityById(id));
    }

    private Tarefa findEntityById(UUID id) {
        return tarefaRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("tarefa.notfound", id));
    }

    private void validateRegrasTarefa(Tarefa tarefa) {
        if (tarefa.getId() != null
                && tarefa.getTarefaPredecessora() != null
                && tarefa.getId().equals(tarefa.getTarefaPredecessora().getId())) {
            throw new RegraDeNegocioException("tarefa.autoDependencia");
        }
        if (Boolean.TRUE.equals(tarefa.getBloqueada())
                && (tarefa.getMotivoBloqueio() == null || tarefa.getMotivoBloqueio().isBlank())) {
            throw new RegraDeNegocioException("tarefa.motivoBloqueioObrigatorio");
        }
    }
}