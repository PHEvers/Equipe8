package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.ProjetoRequestDto;
import com.novacode.gmud.dto.response.ProjetoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.ProjetoMapper;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.repository.ProjetoRepository;

@Service
@Transactional
public class ProjetoServiceImpl implements ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final ProjetoMapper projetoMapper;

    public ProjetoServiceImpl(ProjetoRepository projetoRepository, ProjetoMapper projetoMapper) {
        this.projetoRepository = projetoRepository;
        this.projetoMapper = projetoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjetoResponseDto> findAll(Pageable pageable) {
        return projetoRepository.findAll(pageable).map(projetoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjetoResponseDto> findAll(
            Pageable pageable,
            UUID unidadeNegocioId,
            UUID equipeId,
            UUID clienteId,
            UUID contratoId,
            UUID gestorId,
            String codigo,
            String nome,
            String status,
            String prioridade,
            Boolean emRisco,
            Boolean ativo) {
        PredicateSpecification<Projeto> filtros = PredicateSpecification.unrestricted();

        if (unidadeNegocioId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("unidadeNegocio").get("id"), unidadeNegocioId));
        }
        if (equipeId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("equipe").get("id"), equipeId));
        }
        if (clienteId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("cliente").get("id"), clienteId));
        }
        if (contratoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("contrato").get("id"), contratoId));
        }
        if (gestorId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("gestor").get("id"), gestorId));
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
        if (status != null && !status.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("status"), status.trim().toUpperCase()));
        }
        if (prioridade != null && !prioridade.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("prioridade"), prioridade.trim().toUpperCase()));
        }
        if (emRisco != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("emRisco"), emRisco));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return projetoRepository.findBy(filtros, query -> query.page(pageable))
                .map(projetoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjetoResponseDto findById(UUID id) {
        return projetoMapper.toResponse(findEntityById(id));
    }

    @Override
    public ProjetoResponseDto create(ProjetoRequestDto dto) {
        Projeto entity = projetoMapper.toModel(dto);
        return projetoMapper.toResponse(projetoRepository.save(entity));
    }

    @Override
    public ProjetoResponseDto update(UUID id, ProjetoRequestDto dto) {
        Projeto entity = findEntityById(id);
        projetoMapper.updateModel(dto, entity);
        return projetoMapper.toResponse(projetoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        projetoRepository.delete(findEntityById(id));
    }

    private Projeto findEntityById(UUID id) {
        return projetoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("projeto.notfound", id));
    }
}