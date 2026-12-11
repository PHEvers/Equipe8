package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.SobreposicaoEscopoRequestDto;
import com.novacode.gmud.dto.response.SobreposicaoEscopoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.SobreposicaoEscopoMapper;
import com.novacode.gmud.model.SobreposicaoEscopo;
import com.novacode.gmud.repository.SobreposicaoEscopoRepository;

@Service
@Transactional
public class SobreposicaoEscopoServiceImpl implements SobreposicaoEscopoService {

    private final SobreposicaoEscopoRepository sobreposicaoEscopoRepository;
    private final SobreposicaoEscopoMapper sobreposicaoEscopoMapper;

    public SobreposicaoEscopoServiceImpl(
            SobreposicaoEscopoRepository sobreposicaoEscopoRepository,
            SobreposicaoEscopoMapper sobreposicaoEscopoMapper) {
        this.sobreposicaoEscopoRepository = sobreposicaoEscopoRepository;
        this.sobreposicaoEscopoMapper = sobreposicaoEscopoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SobreposicaoEscopoResponseDto> findAll(Pageable pageable) {
        return sobreposicaoEscopoRepository.findAll(pageable)
                .map(sobreposicaoEscopoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SobreposicaoEscopoResponseDto> findAll(
            Pageable pageable, UUID projetoOrigemId, UUID projetoDestinoId, String status) {
        PredicateSpecification<SobreposicaoEscopo> filtros = PredicateSpecification.unrestricted();

        if (projetoOrigemId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("projetoOrigem").get("id"), projetoOrigemId));
        }
        if (projetoDestinoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("projetoDestino").get("id"), projetoDestinoId));
        }
        if (status != null && !status.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("status"), status.trim().toUpperCase()));
        }

        return sobreposicaoEscopoRepository.findBy(filtros, query -> query.page(pageable))
                .map(sobreposicaoEscopoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public SobreposicaoEscopoResponseDto findById(UUID id) {
        return sobreposicaoEscopoMapper.toResponse(findEntityById(id));
    }

    @Override
    public SobreposicaoEscopoResponseDto create(SobreposicaoEscopoRequestDto dto) {
        SobreposicaoEscopo entity = sobreposicaoEscopoMapper.toModel(dto);
        validateProjetosDistintos(entity);
        return sobreposicaoEscopoMapper.toResponse(sobreposicaoEscopoRepository.save(entity));
    }

    @Override
    public SobreposicaoEscopoResponseDto update(UUID id, SobreposicaoEscopoRequestDto dto) {
        SobreposicaoEscopo entity = findEntityById(id);
        sobreposicaoEscopoMapper.updateModel(dto, entity);
        validateProjetosDistintos(entity);
        return sobreposicaoEscopoMapper.toResponse(sobreposicaoEscopoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        sobreposicaoEscopoRepository.delete(findEntityById(id));
    }

    private SobreposicaoEscopo findEntityById(UUID id) {
        return sobreposicaoEscopoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("sobreposicaoEscopo.notfound", id));
    }

    private void validateProjetosDistintos(SobreposicaoEscopo entity) {
        if (entity.getProjetoOrigem() != null
                && entity.getProjetoDestino() != null
                && entity.getProjetoOrigem().getId().equals(entity.getProjetoDestino().getId())) {
            throw new RegraDeNegocioException("sobreposicaoEscopo.projetosIguais");
        }
    }
}