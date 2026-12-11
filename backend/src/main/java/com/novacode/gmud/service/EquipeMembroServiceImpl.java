package com.novacode.gmud.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.EquipeMembroRequestDto;
import com.novacode.gmud.dto.response.EquipeMembroResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.EquipeMembroMapper;
import com.novacode.gmud.model.EquipeMembro;
import com.novacode.gmud.repository.EquipeMembroRepository;

@Service
@Transactional
public class EquipeMembroServiceImpl implements EquipeMembroService {

    private final EquipeMembroRepository equipeMembroRepository;
    private final EquipeMembroMapper equipeMembroMapper;

    public EquipeMembroServiceImpl(
            EquipeMembroRepository equipeMembroRepository,
            EquipeMembroMapper equipeMembroMapper) {
        this.equipeMembroRepository = equipeMembroRepository;
        this.equipeMembroMapper = equipeMembroMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EquipeMembroResponseDto> findAll(Pageable pageable) {
        return equipeMembroRepository.findAll(pageable).map(equipeMembroMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EquipeMembroResponseDto> findAll(
            Pageable pageable, UUID equipeId, UUID userId, LocalDate dataEntradaApos, Boolean ativo) {
        PredicateSpecification<EquipeMembro> filtros = PredicateSpecification.unrestricted();

        if (equipeId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("equipe").get("id"), equipeId));
        }
        if (userId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("user").get("id"), userId));
        }
        if (dataEntradaApos != null) {
            filtros = filtros.and((from, builder) ->
                    builder.greaterThanOrEqualTo(from.get("dataEntrada"), dataEntradaApos));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return equipeMembroRepository.findBy(filtros, query -> query.page(pageable))
                .map(equipeMembroMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public EquipeMembroResponseDto findById(UUID id) {
        return equipeMembroMapper.toResponse(findEntityById(id));
    }

    @Override
    public EquipeMembroResponseDto create(EquipeMembroRequestDto dto) {
        EquipeMembro entity = equipeMembroMapper.toModel(dto);
        return equipeMembroMapper.toResponse(equipeMembroRepository.save(entity));
    }

    @Override
    public EquipeMembroResponseDto update(UUID id, EquipeMembroRequestDto dto) {
        EquipeMembro entity = findEntityById(id);
        equipeMembroMapper.updateModel(dto, entity);
        return equipeMembroMapper.toResponse(equipeMembroRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        equipeMembroRepository.delete(findEntityById(id));
    }

    private EquipeMembro findEntityById(UUID id) {
        return equipeMembroRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("equipeMembro.notfound", id));
    }
}