package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.KanbanBoardRequestDto;
import com.novacode.gmud.dto.response.KanbanBoardResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.KanbanBoardMapper;
import com.novacode.gmud.model.KanbanBoard;
import com.novacode.gmud.repository.KanbanBoardRepository;

@Service
@Transactional
public class KanbanBoardServiceImpl implements KanbanBoardService {

    private final KanbanBoardRepository kanbanBoardRepository;
    private final KanbanBoardMapper kanbanBoardMapper;

    public KanbanBoardServiceImpl(
            KanbanBoardRepository kanbanBoardRepository,
            KanbanBoardMapper kanbanBoardMapper) {
        this.kanbanBoardRepository = kanbanBoardRepository;
        this.kanbanBoardMapper = kanbanBoardMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanBoardResponseDto> findAll(Pageable pageable) {
        return kanbanBoardRepository.findAll(pageable).map(kanbanBoardMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanBoardResponseDto> findAll(
            Pageable pageable,
            UUID unidadeNegocioId,
            UUID equipeId,
            UUID projetoId,
            String codigo,
            String nome,
            String tipo,
            Boolean ativo) {
        PredicateSpecification<KanbanBoard> filtros = PredicateSpecification.unrestricted();

        if (unidadeNegocioId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("unidadeNegocio").get("id"), unidadeNegocioId));
        }
        if (equipeId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("equipe").get("id"), equipeId));
        }
        if (projetoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("projeto").get("id"), projetoId));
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
        if (tipo != null && !tipo.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tipo"), tipo.trim().toUpperCase()));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return kanbanBoardRepository.findBy(filtros, query -> query.page(pageable))
                .map(kanbanBoardMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public KanbanBoardResponseDto findById(UUID id) {
        return kanbanBoardMapper.toResponse(findEntityById(id));
    }

    @Override
    public KanbanBoardResponseDto create(KanbanBoardRequestDto dto) {
        KanbanBoard entity = kanbanBoardMapper.toModel(dto);
        validateEscopo(entity);
        return kanbanBoardMapper.toResponse(kanbanBoardRepository.save(entity));
    }

    @Override
    public KanbanBoardResponseDto update(UUID id, KanbanBoardRequestDto dto) {
        KanbanBoard entity = findEntityById(id);
        kanbanBoardMapper.updateModel(dto, entity);
        validateEscopo(entity);
        return kanbanBoardMapper.toResponse(kanbanBoardRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        kanbanBoardRepository.delete(findEntityById(id));
    }

    private KanbanBoard findEntityById(UUID id) {
        return kanbanBoardRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("kanbanBoard.notfound", id));
    }

    private void validateEscopo(KanbanBoard board) {
        boolean temUnidade = board.getUnidadeNegocio() != null;
        boolean temEquipe = board.getEquipe() != null;
        boolean temProjeto = board.getProjeto() != null;

        if (!temUnidade && !temEquipe && !temProjeto) {
            throw new RegraDeNegocioException("kanbanBoard.escopoObrigatorio");
        }
        if ((temEquipe || temProjeto) && !temUnidade) {
            throw new RegraDeNegocioException("kanbanBoard.unidadeObrigatoriaParaEscopo");
        }
    }
}