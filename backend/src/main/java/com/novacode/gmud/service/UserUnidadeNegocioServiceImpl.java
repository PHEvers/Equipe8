package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.UserUnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UserUnidadeNegocioResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.UserUnidadeNegocioMapper;
import com.novacode.gmud.model.UserUnidadeNegocio;
import com.novacode.gmud.model.UserUnidadeNegocio.UserUnidadeNegocioId;
import com.novacode.gmud.repository.UserUnidadeNegocioRepository;

@Service
@Transactional
public class UserUnidadeNegocioServiceImpl implements UserUnidadeNegocioService {

    private final UserUnidadeNegocioRepository userUnidadeNegocioRepository;
    private final UserUnidadeNegocioMapper userUnidadeNegocioMapper;

    public UserUnidadeNegocioServiceImpl(
            UserUnidadeNegocioRepository userUnidadeNegocioRepository,
            UserUnidadeNegocioMapper userUnidadeNegocioMapper) {
        this.userUnidadeNegocioRepository = userUnidadeNegocioRepository;
        this.userUnidadeNegocioMapper = userUnidadeNegocioMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserUnidadeNegocioResponseDto> findAll(Pageable pageable) {
        return userUnidadeNegocioRepository.findAll(pageable)
                .map(userUnidadeNegocioMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserUnidadeNegocioResponseDto> findAll(
            Pageable pageable, UUID userId, UUID unidadeNegocioId, Boolean gestorUnidade) {
        PredicateSpecification<UserUnidadeNegocio> filtros = PredicateSpecification.unrestricted();

        if (userId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("id").get("userId"), userId));
        }
        if (unidadeNegocioId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("id").get("unidadeNegocioId"), unidadeNegocioId));
        }
        if (gestorUnidade != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("gestorUnidade"), gestorUnidade));
        }

        return userUnidadeNegocioRepository.findBy(filtros, query -> query.page(pageable))
                .map(userUnidadeNegocioMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserUnidadeNegocioResponseDto findById(UserUnidadeNegocioId id) {
        return userUnidadeNegocioMapper.toResponse(findEntityById(id));
    }

    @Override
    public UserUnidadeNegocioResponseDto create(UserUnidadeNegocioRequestDto dto) {
        UserUnidadeNegocio entity = userUnidadeNegocioMapper.toModel(dto);
        return userUnidadeNegocioMapper.toResponse(userUnidadeNegocioRepository.save(entity));
    }

    @Override
    public UserUnidadeNegocioResponseDto update(UserUnidadeNegocioId id, UserUnidadeNegocioRequestDto dto) {
        UserUnidadeNegocio entity = findEntityById(id);
        userUnidadeNegocioMapper.updateModel(dto, entity);
        return userUnidadeNegocioMapper.toResponse(userUnidadeNegocioRepository.save(entity));
    }

    @Override
    public void delete(UserUnidadeNegocioId id) {
        userUnidadeNegocioRepository.delete(findEntityById(id));
    }

    private UserUnidadeNegocio findEntityById(UserUnidadeNegocioId id) {
        return userUnidadeNegocioRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("userUnidadeNegocio.notfound", id));
    }
}