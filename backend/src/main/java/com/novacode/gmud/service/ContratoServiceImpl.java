package com.novacode.gmud.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.ContratoRequestDto;
import com.novacode.gmud.dto.response.ContratoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.ContratoMapper;
import com.novacode.gmud.model.Contrato;
import com.novacode.gmud.repository.ContratoRepository;

@Service
@Transactional
public class ContratoServiceImpl implements ContratoService {

    private final ContratoRepository contratoRepository;
    private final ContratoMapper contratoMapper;

    public ContratoServiceImpl(
            ContratoRepository contratoRepository, ContratoMapper contratoMapper) {
        this.contratoRepository = contratoRepository;
        this.contratoMapper = contratoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ContratoResponseDto> findAll(Pageable pageable) {
        return contratoRepository.findAll(pageable).map(contratoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ContratoResponseDto> findAll(
            Pageable pageable,
            UUID clienteId,
            String codigo,
            String nome,
            String modeloCobranca,
            String moeda,
            LocalDate dataInicioApos,
            Boolean ativo) {
        PredicateSpecification<Contrato> filtros = PredicateSpecification.unrestricted();

        if (clienteId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("cliente").get("id"), clienteId));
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
        if (modeloCobranca != null && !modeloCobranca.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("modeloCobranca"), modeloCobranca.trim().toUpperCase()));
        }
        if (moeda != null && !moeda.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("moeda"), moeda.trim().toUpperCase()));
        }
        if (dataInicioApos != null) {
            filtros = filtros.and((from, builder) ->
                    builder.greaterThanOrEqualTo(from.get("dataInicio"), dataInicioApos));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return contratoRepository.findBy(filtros, query -> query.page(pageable))
                .map(contratoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ContratoResponseDto findById(UUID id) {
        return contratoMapper.toResponse(findEntityById(id));
    }

    @Override
    public ContratoResponseDto create(ContratoRequestDto dto) {
        Contrato entity = contratoMapper.toModel(dto);
        validatePeriodo(entity);
        return contratoMapper.toResponse(contratoRepository.save(entity));
    }

    @Override
    public ContratoResponseDto update(UUID id, ContratoRequestDto dto) {
        Contrato entity = findEntityById(id);
        contratoMapper.updateModel(dto, entity);
        validatePeriodo(entity);
        return contratoMapper.toResponse(contratoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        contratoRepository.delete(findEntityById(id));
    }

    private Contrato findEntityById(UUID id) {
        return contratoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("contrato.notfound", id));
    }

    private void validatePeriodo(Contrato contrato) {
        if (contrato.getDataFim() != null
                && contrato.getDataInicio() != null
                && contrato.getDataFim().isBefore(contrato.getDataInicio())) {
            throw new RegraDeNegocioException("contrato.periodo.invalido");
        }
    }
}