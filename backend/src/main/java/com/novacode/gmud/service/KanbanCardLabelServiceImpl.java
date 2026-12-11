package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.KanbanCardLabelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.KanbanCardLabelMapper;
import com.novacode.gmud.model.KanbanCardLabel;
import com.novacode.gmud.repository.KanbanCardLabelRepository;

@Service
@Transactional
public class KanbanCardLabelServiceImpl implements KanbanCardLabelService {

    private final KanbanCardLabelRepository kanbanCardLabelRepository;
    private final KanbanCardLabelMapper kanbanCardLabelMapper;

    public KanbanCardLabelServiceImpl(
            KanbanCardLabelRepository kanbanCardLabelRepository,
            KanbanCardLabelMapper kanbanCardLabelMapper) {
        this.kanbanCardLabelRepository = kanbanCardLabelRepository;
        this.kanbanCardLabelMapper = kanbanCardLabelMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanCardLabelResponseDto> findAll(Pageable pageable) {
        return kanbanCardLabelRepository.findAll(pageable).map(kanbanCardLabelMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanCardLabelResponseDto> findAll(Pageable pageable, UUID boardId, String nome) {
        PredicateSpecification<KanbanCardLabel> filtros = PredicateSpecification.unrestricted();

        if (boardId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("board").get("id"), boardId));
        }
        if (nome != null && !nome.isBlank()) {
            String filtro = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nome")), filtro));
        }

        return kanbanCardLabelRepository.findBy(filtros, query -> query.page(pageable))
                .map(kanbanCardLabelMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public KanbanCardLabelResponseDto findById(UUID id) {
        return kanbanCardLabelMapper.toResponse(findEntityById(id));
    }

    @Override
    public KanbanCardLabelResponseDto create(KanbanCardLabelRequestDto dto) {
        KanbanCardLabel entity = kanbanCardLabelMapper.toModel(dto);
        return kanbanCardLabelMapper.toResponse(kanbanCardLabelRepository.save(entity));
    }

    @Override
    public KanbanCardLabelResponseDto update(UUID id, KanbanCardLabelRequestDto dto) {
        KanbanCardLabel entity = findEntityById(id);
        kanbanCardLabelMapper.updateModel(dto, entity);
        return kanbanCardLabelMapper.toResponse(kanbanCardLabelRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        kanbanCardLabelRepository.delete(findEntityById(id));
    }

    private KanbanCardLabel findEntityById(UUID id) {
        return kanbanCardLabelRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("kanbanCardLabel.notfound", id));
    }
}