package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.UnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UnidadeNegocioResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.UnidadeNegocioMapper;
import com.novacode.gmud.model.UnidadeNegocio;
import com.novacode.gmud.repository.UnidadeNegocioRepository;

@Service
@Transactional
public class UnidadeNegocioServiceImpl implements UnidadeNegocioService {

    private final UnidadeNegocioRepository unidadeNegocioRepository;
    private final UnidadeNegocioMapper unidadeNegocioMapper;

    public UnidadeNegocioServiceImpl(
            UnidadeNegocioRepository unidadeNegocioRepository,
            UnidadeNegocioMapper unidadeNegocioMapper) {
        this.unidadeNegocioRepository = unidadeNegocioRepository;
        this.unidadeNegocioMapper = unidadeNegocioMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UnidadeNegocioResponseDto> findAll(Pageable pageable) {
        return unidadeNegocioRepository.findAll(pageable).map(unidadeNegocioMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UnidadeNegocioResponseDto> findAll(
            Pageable pageable, String codigo, String nome, String cidadeUf, Boolean ativo) {
        PredicateSpecification<UnidadeNegocio> filtros = PredicateSpecification.unrestricted();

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
        if (cidadeUf != null && !cidadeUf.isBlank()) {
            String filtro = "%" + cidadeUf.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("cidadeUf")), filtro));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return unidadeNegocioRepository.findBy(filtros, query -> query.page(pageable))
                .map(unidadeNegocioMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UnidadeNegocioResponseDto findById(UUID id) {
        return unidadeNegocioMapper.toResponse(findEntityById(id));
    }

    @Override
    public UnidadeNegocioResponseDto create(UnidadeNegocioRequestDto dto) {
        // TODO: validar duplicidade de codigo/nome via repository se desejar RegraDeNegocioException
        UnidadeNegocio entity = unidadeNegocioMapper.toModel(dto);
        return unidadeNegocioMapper.toResponse(unidadeNegocioRepository.save(entity));
    }

    @Override
    public UnidadeNegocioResponseDto update(UUID id, UnidadeNegocioRequestDto dto) {
        UnidadeNegocio entity = findEntityById(id);
        unidadeNegocioMapper.updateModel(dto, entity);
        return unidadeNegocioMapper.toResponse(unidadeNegocioRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        unidadeNegocioRepository.delete(findEntityById(id));
    }

    private UnidadeNegocio findEntityById(UUID id) {
        return unidadeNegocioRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("unidadeNegocio.notfound", id));
    }
}