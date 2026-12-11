package com.novacode.gmud.service;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.KanbanCardHistoricoRequestDto;
import com.novacode.gmud.dto.response.KanbanCardHistoricoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.KanbanCardHistoricoMapper;
import com.novacode.gmud.model.KanbanCardHistorico;
import com.novacode.gmud.repository.KanbanCardHistoricoRepository;

@Service
@Transactional
public class KanbanCardHistoricoServiceImpl implements KanbanCardHistoricoService {

    private final KanbanCardHistoricoRepository kanbanCardHistoricoRepository;
    private final KanbanCardHistoricoMapper kanbanCardHistoricoMapper;

    public KanbanCardHistoricoServiceImpl(
            KanbanCardHistoricoRepository kanbanCardHistoricoRepository,
            KanbanCardHistoricoMapper kanbanCardHistoricoMapper) {
        this.kanbanCardHistoricoRepository = kanbanCardHistoricoRepository;
        this.kanbanCardHistoricoMapper = kanbanCardHistoricoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanCardHistoricoResponseDto> findAll(Pageable pageable) {
        return kanbanCardHistoricoRepository.findAll(pageable)
                .map(kanbanCardHistoricoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanCardHistoricoResponseDto> findAll(
            Pageable pageable,
            UUID cardId,
            UUID colunaOrigemId,
            UUID colunaDestinoId,
            UUID usuarioId) {
        PredicateSpecification<KanbanCardHistorico> filtros = PredicateSpecification.unrestricted();

        if (cardId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("card").get("id"), cardId));
        }
        if (colunaOrigemId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("colunaOrigem").get("id"), colunaOrigemId));
        }
        if (colunaDestinoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("colunaDestino").get("id"), colunaDestinoId));
        }
        if (usuarioId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("usuario").get("id"), usuarioId));
        }

        return kanbanCardHistoricoRepository.findBy(filtros, query -> query.page(pageable))
                .map(kanbanCardHistoricoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public KanbanCardHistoricoResponseDto findById(UUID id) {
        return kanbanCardHistoricoMapper.toResponse(findEntityById(id));
    }

    @Override
    public KanbanCardHistoricoResponseDto create(KanbanCardHistoricoRequestDto dto) {
        KanbanCardHistorico entity = kanbanCardHistoricoMapper.toModel(dto);
        if (entity.getMovimentadoEm() == null) {
            entity.setMovimentadoEm(OffsetDateTime.now());
        }
        validateColunas(entity);
        return kanbanCardHistoricoMapper.toResponse(kanbanCardHistoricoRepository.save(entity));
    }

    @Override
    public KanbanCardHistoricoResponseDto update(UUID id, KanbanCardHistoricoRequestDto dto) {
        KanbanCardHistorico entity = findEntityById(id);
        OffsetDateTime movimentadoAnterior = entity.getMovimentadoEm();
        kanbanCardHistoricoMapper.updateModel(dto, entity);
        if (entity.getMovimentadoEm() == null) {
            entity.setMovimentadoEm(movimentadoAnterior != null ? movimentadoAnterior : OffsetDateTime.now());
        }
        validateColunas(entity);
        return kanbanCardHistoricoMapper.toResponse(kanbanCardHistoricoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        kanbanCardHistoricoRepository.delete(findEntityById(id));
    }

    private KanbanCardHistorico findEntityById(UUID id) {
        return kanbanCardHistoricoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("kanbanCardHistorico.notfound", id));
    }

    private void validateColunas(KanbanCardHistorico historico) {
        if (historico.getColunaOrigem() != null
                && historico.getColunaDestino() != null
                && historico.getColunaOrigem().getId() != null
                && historico.getColunaOrigem().getId().equals(historico.getColunaDestino().getId())) {
            throw new RegraDeNegocioException("kanbanCardHistorico.colunasIguais");
        }
    }
}
