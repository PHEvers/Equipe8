package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.ClienteRequestDto;
import com.novacode.gmud.dto.response.ClienteResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.ClienteMapper;
import com.novacode.gmud.model.Cliente;
import com.novacode.gmud.repository.ClienteRepository;

@Service
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    public ClienteServiceImpl(ClienteRepository clienteRepository, ClienteMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClienteResponseDto> findAll(Pageable pageable) {
        return clienteRepository.findAll(pageable).map(clienteMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClienteResponseDto> findAll(
            Pageable pageable,
            String codigo,
            String nome,
            String segmento,
            String documento,
            UUID responsavelContaId,
            Boolean ativo) {
        PredicateSpecification<Cliente> filtros = PredicateSpecification.unrestricted();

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
        if (segmento != null && !segmento.isBlank()) {
            String filtro = "%" + segmento.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("segmento")), filtro));
        }
        if (documento != null && !documento.isBlank()) {
            String filtro = "%" + documento.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("documento")), filtro));
        }
        if (responsavelContaId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("responsavelConta").get("id"), responsavelContaId));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return clienteRepository.findBy(filtros, query -> query.page(pageable))
                .map(clienteMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDto findById(UUID id) {
        return clienteMapper.toResponse(findEntityById(id));
    }

    @Override
    public ClienteResponseDto create(ClienteRequestDto dto) {
        Cliente entity = clienteMapper.toModel(dto);
        return clienteMapper.toResponse(clienteRepository.save(entity));
    }

    @Override
    public ClienteResponseDto update(UUID id, ClienteRequestDto dto) {
        Cliente entity = findEntityById(id);
        clienteMapper.updateModel(dto, entity);
        return clienteMapper.toResponse(clienteRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        clienteRepository.delete(findEntityById(id));
    }

    private Cliente findEntityById(UUID id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("cliente.notfound", id));
    }
}