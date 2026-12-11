package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.KanbanCardLabelRelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelRelResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.KanbanCardLabelRelMapper;
import com.novacode.gmud.model.KanbanCardLabelRel;
import com.novacode.gmud.repository.KanbanCardLabelRelRepository;

@Service
@Transactional
public class KanbanCardLabelRelServiceImpl implements KanbanCardLabelRelService {

    private final KanbanCardLabelRelRepository kanbanCardLabelRelRepository;
    private final KanbanCardLabelRelMapper kanbanCardLabelRelMapper;

    public KanbanCardLabelRelServiceImpl(
            KanbanCardLabelRelRepository kanbanCardLabelRelRepository,
            KanbanCardLabelRelMapper kanbanCardLabelRelMapper) {
        this.kanbanCardLabelRelRepository = kanbanCardLabelRelRepository;
        this.kanbanCardLabelRelMapper = kanbanCardLabelRelMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanCardLabelRelResponseDto> findAll(Pageable pageable) {
        return kanbanCardLabelRelRepository.findAll(pageable)
                .map(kanbanCardLabelRelMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanCardLabelRelResponseDto> findAll(
            Pageable pageable, UUID cardId, UUID labelId) {
        PredicateSpecification<KanbanCardLabelRel> filtros = PredicateSpecification.unrestricted();

        if (cardId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("card").get("id"), cardId));
        }
        if (labelId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("label").get("id"), labelId));
        }

        return kanbanCardLabelRelRepository.findBy(filtros, query -> query.page(pageable))
                .map(kanbanCardLabelRelMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public KanbanCardLabelRelResponseDto findById(UUID id) {
        return kanbanCardLabelRelMapper.toResponse(findEntityById(id));
    }

    @Override
    public KanbanCardLabelRelResponseDto create(KanbanCardLabelRelRequestDto dto) {
        KanbanCardLabelRel entity = kanbanCardLabelRelMapper.toModel(dto);
        return kanbanCardLabelRelMapper.toResponse(kanbanCardLabelRelRepository.save(entity));
    }

    @Override
    public KanbanCardLabelRelResponseDto update(UUID id, KanbanCardLabelRelRequestDto dto) {
        KanbanCardLabelRel entity = findEntityById(id);
        kanbanCardLabelRelMapper.updateModel(dto, entity);
        return kanbanCardLabelRelMapper.toResponse(kanbanCardLabelRelRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        kanbanCardLabelRelRepository.delete(findEntityById(id));
    }

    private KanbanCardLabelRel findEntityById(UUID id) {
        return kanbanCardLabelRelRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("kanbanCardLabelRel.notfound", id));
    }
}