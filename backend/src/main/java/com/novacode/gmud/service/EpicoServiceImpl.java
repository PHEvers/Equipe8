package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.EpicoRequestDto;
import com.novacode.gmud.dto.response.EpicoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.EpicoMapper;
import com.novacode.gmud.model.Epico;
import com.novacode.gmud.repository.EpicoRepository;

@Service
@Transactional
public class EpicoServiceImpl implements EpicoService {

    private final EpicoRepository epicoRepository;
    private final EpicoMapper epicoMapper;

    public EpicoServiceImpl(EpicoRepository epicoRepository, EpicoMapper epicoMapper) {
        this.epicoRepository = epicoRepository;
        this.epicoMapper = epicoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EpicoResponseDto> findAll(Pageable pageable) {
        return epicoRepository.findAll(pageable).map(epicoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EpicoResponseDto> findAll(
            Pageable pageable, UUID projetoId, String codigo, String nome, Boolean ativo) {
        PredicateSpecification<Epico> filtros = PredicateSpecification.unrestricted();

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
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return epicoRepository.findBy(filtros, query -> query.page(pageable))
                .map(epicoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public EpicoResponseDto findById(UUID id) {
        return epicoMapper.toResponse(findEntityById(id));
    }

    @Override
    public EpicoResponseDto create(EpicoRequestDto dto) {
        Epico entity = epicoMapper.toModel(dto);
        return epicoMapper.toResponse(epicoRepository.save(entity));
    }

    @Override
    public EpicoResponseDto update(UUID id, EpicoRequestDto dto) {
        Epico entity = findEntityById(id);
        epicoMapper.updateModel(dto, entity);
        return epicoMapper.toResponse(epicoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        epicoRepository.delete(findEntityById(id));
    }

    private Epico findEntityById(UUID id) {
        return epicoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("epico.notfound", id));
    }
}