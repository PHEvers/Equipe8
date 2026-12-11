package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.AppUserRequestDto;
import com.novacode.gmud.dto.response.AppUserResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.AppUserMapper;
import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.repository.AppUserRepository;

@Service
@Transactional
public class AppUserServiceImpl implements AppUserService {

    private final AppUserRepository appUserRepository;
    private final AppUserMapper appUserMapper;

    public AppUserServiceImpl(AppUserRepository appUserRepository, AppUserMapper appUserMapper) {
        this.appUserRepository = appUserRepository;
        this.appUserMapper = appUserMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppUserResponseDto> findAll(Pageable pageable) {
        return appUserRepository.findAll(pageable).map(appUserMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppUserResponseDto> findAll(
            Pageable pageable,
            String username,
            String email,
            String fullName,
            String cargoFuncao,
            UUID gestorId,
            Boolean enabled,
            Boolean mfaEnabled) {
        PredicateSpecification<AppUser> filtros = PredicateSpecification.unrestricted();

        if (username != null && !username.isBlank()) {
            String filtro = "%" + username.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("username")), filtro));
        }
        if (email != null && !email.isBlank()) {
            String filtro = "%" + email.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("email")), filtro));
        }
        if (fullName != null && !fullName.isBlank()) {
            String filtro = "%" + fullName.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("fullName")), filtro));
        }
        if (cargoFuncao != null && !cargoFuncao.isBlank()) {
            String filtro = "%" + cargoFuncao.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("cargoFuncao")), filtro));
        }
        if (gestorId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("gestor").get("id"), gestorId));
        }
        if (enabled != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("enabled"), enabled));
        }
        if (mfaEnabled != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("mfaEnabled"), mfaEnabled));
        }

        return appUserRepository.findBy(filtros, query -> query.page(pageable))
                .map(appUserMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AppUserResponseDto findById(UUID id) {
        return appUserMapper.toResponse(findEntityById(id));
    }

    @Override
    public AppUserResponseDto create(AppUserRequestDto dto) {
        AppUser entity = appUserMapper.toModel(dto);
        validateMfaConsistency(entity);
        return appUserMapper.toResponse(appUserRepository.save(entity));
    }

    @Override
    public AppUserResponseDto update(UUID id, AppUserRequestDto dto) {
        AppUser entity = findEntityById(id);
        appUserMapper.updateModel(dto, entity);
        validateMfaConsistency(entity);
        return appUserMapper.toResponse(appUserRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        appUserRepository.delete(findEntityById(id));
    }

    private AppUser findEntityById(UUID id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("appUser.notfound", id));
    }

    private void validateMfaConsistency(AppUser user) {
        if (Boolean.TRUE.equals(user.getMfaEnabled())
                && (user.getTotpSecretEncrypted() == null || user.getTotpSecretEncrypted().isBlank())) {
            throw new RegraDeNegocioException("appUser.mfa.secretRequired");
        }
    }
}