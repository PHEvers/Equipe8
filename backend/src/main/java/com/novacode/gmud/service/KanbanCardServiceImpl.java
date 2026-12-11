package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.KanbanCardRequestDto;
import com.novacode.gmud.dto.response.KanbanCardResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.KanbanCardMapper;
import com.novacode.gmud.model.KanbanCard;
import com.novacode.gmud.repository.KanbanCardRepository;

@Service
@Transactional
public class KanbanCardServiceImpl implements KanbanCardService {

    private final KanbanCardRepository kanbanCardRepository;
    private final KanbanCardMapper kanbanCardMapper;

    public KanbanCardServiceImpl(
            KanbanCardRepository kanbanCardRepository,
            KanbanCardMapper kanbanCardMapper) {
        this.kanbanCardRepository = kanbanCardRepository;
        this.kanbanCardMapper = kanbanCardMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanCardResponseDto> findAll(Pageable pageable) {
        return kanbanCardRepository.findAll(pageable).map(kanbanCardMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanCardResponseDto> findAll(
            Pageable pageable, UUID boardId, UUID colunaId, UUID tarefaId) {
        PredicateSpecification<KanbanCard> filtros = PredicateSpecification.unrestricted();

        if (boardId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("board").get("id"), boardId));
        }
        if (colunaId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("coluna").get("id"), colunaId));
        }
        if (tarefaId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tarefa").get("id"), tarefaId));
        }

        return kanbanCardRepository.findBy(filtros, query -> query.page(pageable))
                .map(kanbanCardMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public KanbanCardResponseDto findById(UUID id) {
        return kanbanCardMapper.toResponse(findEntityById(id));
    }

    @Override
    public KanbanCardResponseDto create(KanbanCardRequestDto dto) {
        KanbanCard entity = kanbanCardMapper.toModel(dto);
        return kanbanCardMapper.toResponse(kanbanCardRepository.save(entity));
    }

    @Override
    public KanbanCardResponseDto update(UUID id, KanbanCardRequestDto dto) {
        KanbanCard entity = findEntityById(id);
        kanbanCardMapper.updateModel(dto, entity);
        return kanbanCardMapper.toResponse(kanbanCardRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        kanbanCardRepository.delete(findEntityById(id));
    }

    private KanbanCard findEntityById(UUID id) {
        return kanbanCardRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("kanbanCard.notfound", id));
    }
}