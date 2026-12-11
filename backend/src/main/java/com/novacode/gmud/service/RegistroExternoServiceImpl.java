package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.RegistroExternoRequestDto;
import com.novacode.gmud.dto.response.RegistroExternoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.RegistroExternoMapper;
import com.novacode.gmud.model.RegistroExterno;
import com.novacode.gmud.repository.RegistroExternoRepository;

@Service
@Transactional
public class RegistroExternoServiceImpl implements RegistroExternoService {

    private final RegistroExternoRepository registroExternoRepository;
    private final RegistroExternoMapper registroExternoMapper;

    public RegistroExternoServiceImpl(
            RegistroExternoRepository registroExternoRepository,
            RegistroExternoMapper registroExternoMapper) {
        this.registroExternoRepository = registroExternoRepository;
        this.registroExternoMapper = registroExternoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RegistroExternoResponseDto> findAll(Pageable pageable) {
        return registroExternoRepository.findAll(pageable)
                .map(registroExternoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RegistroExternoResponseDto> findAll(
            Pageable pageable,
            UUID integracaoId,
            UUID tarefaId,
            String tipoRegistro,
            String identificadorExterno) {
        PredicateSpecification<RegistroExterno> filtros = PredicateSpecification.unrestricted();

        if (integracaoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("integracao").get("id"), integracaoId));
        }
        if (tarefaId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tarefa").get("id"), tarefaId));
        }
        if (tipoRegistro != null && !tipoRegistro.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tipoRegistro"), tipoRegistro.trim().toUpperCase()));
        }
        if (identificadorExterno != null && !identificadorExterno.isBlank()) {
            String filtro = "%" + identificadorExterno.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("identificadorExterno")), filtro));
        }

        return registroExternoRepository.findBy(filtros, query -> query.page(pageable))
                .map(registroExternoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public RegistroExternoResponseDto findById(UUID id) {
        return registroExternoMapper.toResponse(findEntityById(id));
    }

    @Override
    public RegistroExternoResponseDto create(RegistroExternoRequestDto dto) {
        RegistroExterno entity = registroExternoMapper.toModel(dto);
        return registroExternoMapper.toResponse(registroExternoRepository.save(entity));
    }

    @Override
    public RegistroExternoResponseDto update(UUID id, RegistroExternoRequestDto dto) {
        RegistroExterno entity = findEntityById(id);
        registroExternoMapper.updateModel(dto, entity);
        return registroExternoMapper.toResponse(registroExternoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        registroExternoRepository.delete(findEntityById(id));
    }

    private RegistroExterno findEntityById(UUID id) {
        return registroExternoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("registroExterno.notfound", id));
    }
}