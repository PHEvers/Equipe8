package com.novacode.gmud.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.AlocacaoProfissionalRequestDto;
import com.novacode.gmud.dto.response.AlocacaoProfissionalResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.AlocacaoProfissionalMapper;
import com.novacode.gmud.model.AlocacaoProfissional;
import com.novacode.gmud.repository.AlocacaoProfissionalRepository;

@Service
@Transactional
public class AlocacaoProfissionalServiceImpl implements AlocacaoProfissionalService {

    private final AlocacaoProfissionalRepository alocacaoProfissionalRepository;
    private final AlocacaoProfissionalMapper alocacaoProfissionalMapper;

    public AlocacaoProfissionalServiceImpl(
            AlocacaoProfissionalRepository alocacaoProfissionalRepository,
            AlocacaoProfissionalMapper alocacaoProfissionalMapper) {
        this.alocacaoProfissionalRepository = alocacaoProfissionalRepository;
        this.alocacaoProfissionalMapper = alocacaoProfissionalMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AlocacaoProfissionalResponseDto> findAll(Pageable pageable) {
        return alocacaoProfissionalRepository.findAll(pageable)
                .map(alocacaoProfissionalMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AlocacaoProfissionalResponseDto> findAll(
            Pageable pageable,
            UUID userId,
            UUID contratoId,
            UUID projetoId,
            LocalDate dataInicioApos,
            Boolean faturavel,
            Boolean ativo) {
        PredicateSpecification<AlocacaoProfissional> filtros = PredicateSpecification.unrestricted();

        if (userId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("user").get("id"), userId));
        }
        if (contratoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("contrato").get("id"), contratoId));
        }
        if (projetoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("projeto").get("id"), projetoId));
        }
        if (dataInicioApos != null) {
            filtros = filtros.and((from, builder) ->
                    builder.greaterThanOrEqualTo(from.get("dataInicio"), dataInicioApos));
        }
        if (faturavel != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("faturavel"), faturavel));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return alocacaoProfissionalRepository.findBy(filtros, query -> query.page(pageable))
                .map(alocacaoProfissionalMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AlocacaoProfissionalResponseDto findById(UUID id) {
        return alocacaoProfissionalMapper.toResponse(findEntityById(id));
    }

    @Override
    public AlocacaoProfissionalResponseDto create(AlocacaoProfissionalRequestDto dto) {
        AlocacaoProfissional entity = alocacaoProfissionalMapper.toModel(dto);
        return alocacaoProfissionalMapper.toResponse(alocacaoProfissionalRepository.save(entity));
    }

    @Override
    public AlocacaoProfissionalResponseDto update(UUID id, AlocacaoProfissionalRequestDto dto) {
        AlocacaoProfissional entity = findEntityById(id);
        alocacaoProfissionalMapper.updateModel(dto, entity);
        return alocacaoProfissionalMapper.toResponse(alocacaoProfissionalRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        alocacaoProfissionalRepository.delete(findEntityById(id));
    }

    private AlocacaoProfissional findEntityById(UUID id) {
        return alocacaoProfissionalRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("alocacaoProfissional.notfound", id));
    }
}