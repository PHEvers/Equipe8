package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.AnexoRequestDto;
import com.novacode.gmud.dto.response.AnexoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.AnexoMapper;
import com.novacode.gmud.model.Anexo;
import com.novacode.gmud.repository.AnexoRepository;

@Service
@Transactional
public class AnexoServiceImpl implements AnexoService {

    private final AnexoRepository anexoRepository;
    private final AnexoMapper anexoMapper;

    public AnexoServiceImpl(AnexoRepository anexoRepository, AnexoMapper anexoMapper) {
        this.anexoRepository = anexoRepository;
        this.anexoMapper = anexoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AnexoResponseDto> findAll(Pageable pageable) {
        return anexoRepository.findAll(pageable).map(anexoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AnexoResponseDto> findAll(
            Pageable pageable,
            UUID tarefaId,
            UUID kanbanCardId,
            UUID timesheetItemId,
            UUID enviadoPorId,
            String categoria,
            String nomeArquivo) {
        PredicateSpecification<Anexo> filtros = PredicateSpecification.unrestricted();

        if (tarefaId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tarefa").get("id"), tarefaId));
        }
        if (kanbanCardId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("kanbanCard").get("id"), kanbanCardId));
        }
        if (timesheetItemId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("timesheetItem").get("id"), timesheetItemId));
        }
        if (enviadoPorId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("enviadoPor").get("id"), enviadoPorId));
        }
        if (categoria != null && !categoria.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("categoria"), categoria.trim().toUpperCase()));
        }
        if (nomeArquivo != null && !nomeArquivo.isBlank()) {
            String filtro = "%" + nomeArquivo.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nomeArquivo")), filtro));
        }

        return anexoRepository.findBy(filtros, query -> query.page(pageable))
                .map(anexoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AnexoResponseDto findById(UUID id) {
        return anexoMapper.toResponse(findEntityById(id));
    }

    @Override
    public AnexoResponseDto create(AnexoRequestDto dto) {
        Anexo entity = anexoMapper.toModel(dto);
        validateReferencia(entity);
        return anexoMapper.toResponse(anexoRepository.save(entity));
    }

    @Override
    public AnexoResponseDto update(UUID id, AnexoRequestDto dto) {
        Anexo entity = findEntityById(id);
        anexoMapper.updateModel(dto, entity);
        validateReferencia(entity);
        return anexoMapper.toResponse(anexoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        anexoRepository.delete(findEntityById(id));
    }

    private Anexo findEntityById(UUID id) {
        return anexoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("anexo.notfound", id));
    }

    private void validateReferencia(Anexo anexo) {
        if (anexo.getTarefa() == null
                && anexo.getKanbanCard() == null
                && anexo.getTimesheetItem() == null) {
            throw new RegraDeNegocioException("anexo.referenciaObrigatoria");
        }
    }
}