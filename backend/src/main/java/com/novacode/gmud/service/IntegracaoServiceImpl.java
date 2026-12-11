package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.IntegracaoRequestDto;
import com.novacode.gmud.dto.response.IntegracaoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.IntegracaoMapper;
import com.novacode.gmud.model.Integracao;
import com.novacode.gmud.repository.IntegracaoRepository;

@Service
@Transactional
public class IntegracaoServiceImpl implements IntegracaoService {

    private final IntegracaoRepository integracaoRepository;
    private final IntegracaoMapper integracaoMapper;

    public IntegracaoServiceImpl(
            IntegracaoRepository integracaoRepository, IntegracaoMapper integracaoMapper) {
        this.integracaoRepository = integracaoRepository;
        this.integracaoMapper = integracaoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IntegracaoResponseDto> findAll(Pageable pageable) {
        return integracaoRepository.findAll(pageable).map(integracaoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IntegracaoResponseDto> findAll(
            Pageable pageable,
            UUID unidadeNegocioId,
            UUID equipeId,
            String nome,
            String tipo,
            String sistema,
            Boolean ativo) {
        PredicateSpecification<Integracao> filtros = PredicateSpecification.unrestricted();

        if (unidadeNegocioId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("unidadeNegocio").get("id"), unidadeNegocioId));
        }
        if (equipeId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("equipe").get("id"), equipeId));
        }
        if (nome != null && !nome.isBlank()) {
            String filtro = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nome")), filtro));
        }
        if (tipo != null && !tipo.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tipo"), tipo.trim().toUpperCase()));
        }
        if (sistema != null && !sistema.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("sistema"), sistema.trim().toUpperCase()));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return integracaoRepository.findBy(filtros, query -> query.page(pageable))
                .map(integracaoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public IntegracaoResponseDto findById(UUID id) {
        return integracaoMapper.toResponse(findEntityById(id));
    }

    @Override
    public IntegracaoResponseDto create(IntegracaoRequestDto dto) {
        Integracao entity = integracaoMapper.toModel(dto);
        validateEscopo(entity);
        return integracaoMapper.toResponse(integracaoRepository.save(entity));
    }

    @Override
    public IntegracaoResponseDto update(UUID id, IntegracaoRequestDto dto) {
        Integracao entity = findEntityById(id);
        integracaoMapper.updateModel(dto, entity);
        validateEscopo(entity);
        return integracaoMapper.toResponse(integracaoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        integracaoRepository.delete(findEntityById(id));
    }

    private Integracao findEntityById(UUID id) {
        return integracaoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("integracao.notfound", id));
    }

    private void validateEscopo(Integracao entity) {
        if (entity.getEquipe() != null && entity.getUnidadeNegocio() == null) {
            throw new RegraDeNegocioException("integracao.equipeSemUnidade");
        }
    }
}