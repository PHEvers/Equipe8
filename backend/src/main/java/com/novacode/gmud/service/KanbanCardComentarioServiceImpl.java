package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.KanbanCardComentarioRequestDto;
import com.novacode.gmud.dto.response.KanbanCardComentarioResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.KanbanCardComentarioMapper;
import com.novacode.gmud.model.KanbanCardComentario;
import com.novacode.gmud.repository.KanbanCardComentarioRepository;

@Service
@Transactional
public class KanbanCardComentarioServiceImpl implements KanbanCardComentarioService {

    private final KanbanCardComentarioRepository kanbanCardComentarioRepository;
    private final KanbanCardComentarioMapper kanbanCardComentarioMapper;

    public KanbanCardComentarioServiceImpl(
            KanbanCardComentarioRepository kanbanCardComentarioRepository,
            KanbanCardComentarioMapper kanbanCardComentarioMapper) {
        this.kanbanCardComentarioRepository = kanbanCardComentarioRepository;
        this.kanbanCardComentarioMapper = kanbanCardComentarioMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanCardComentarioResponseDto> findAll(Pageable pageable) {
        return kanbanCardComentarioRepository.findAll(pageable)
                .map(kanbanCardComentarioMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KanbanCardComentarioResponseDto> findAll(
            Pageable pageable, UUID cardId, UUID userId, String comentario) {
        PredicateSpecification<KanbanCardComentario> filtros = PredicateSpecification.unrestricted();

        if (cardId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("card").get("id"), cardId));
        }
        if (userId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("user").get("id"), userId));
        }
        if (comentario != null && !comentario.isBlank()) {
            String filtro = "%" + comentario.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("comentario")), filtro));
        }

        return kanbanCardComentarioRepository.findBy(filtros, query -> query.page(pageable))
                .map(kanbanCardComentarioMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public KanbanCardComentarioResponseDto findById(UUID id) {
        return kanbanCardComentarioMapper.toResponse(findEntityById(id));
    }

    @Override
    public KanbanCardComentarioResponseDto create(KanbanCardComentarioRequestDto dto) {
        KanbanCardComentario entity = kanbanCardComentarioMapper.toModel(dto);
        return kanbanCardComentarioMapper.toResponse(kanbanCardComentarioRepository.save(entity));
    }

    @Override
    public KanbanCardComentarioResponseDto update(UUID id, KanbanCardComentarioRequestDto dto) {
        KanbanCardComentario entity = findEntityById(id);
        kanbanCardComentarioMapper.updateModel(dto, entity);
        return kanbanCardComentarioMapper.toResponse(kanbanCardComentarioRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        kanbanCardComentarioRepository.delete(findEntityById(id));
    }

    private KanbanCardComentario findEntityById(UUID id) {
        return kanbanCardComentarioRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("kanbanCardComentario.notfound", id));
    }
}