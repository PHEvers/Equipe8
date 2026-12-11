package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.MfaChallengeRequestDto;
import com.novacode.gmud.dto.response.MfaChallengeResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.MfaChallengeMapper;
import com.novacode.gmud.model.MfaChallenge;
import com.novacode.gmud.repository.MfaChallengeRepository;

@Service
@Transactional
public class MfaChallengeServiceImpl implements MfaChallengeService {

    private final MfaChallengeRepository mfaChallengeRepository;
    private final MfaChallengeMapper mfaChallengeMapper;

    public MfaChallengeServiceImpl(
            MfaChallengeRepository mfaChallengeRepository,
            MfaChallengeMapper mfaChallengeMapper) {
        this.mfaChallengeRepository = mfaChallengeRepository;
        this.mfaChallengeMapper = mfaChallengeMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MfaChallengeResponseDto> findAll(Pageable pageable) {
        return mfaChallengeRepository.findAll(pageable).map(mfaChallengeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MfaChallengeResponseDto> findAll(
            Pageable pageable, UUID userId, String challengeType, Integer maxFailedAttempts) {
        PredicateSpecification<MfaChallenge> filtros = PredicateSpecification.unrestricted();

        if (userId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("user").get("id"), userId));
        }
        if (challengeType != null && !challengeType.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("challengeType"), challengeType.trim().toUpperCase()));
        }
        if (maxFailedAttempts != null) {
            filtros = filtros.and((from, builder) ->
                    builder.lessThanOrEqualTo(from.get("failedAttempts"), maxFailedAttempts));
        }

        return mfaChallengeRepository.findBy(filtros, query -> query.page(pageable))
                .map(mfaChallengeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public MfaChallengeResponseDto findById(UUID id) {
        return mfaChallengeMapper.toResponse(findEntityById(id));
    }

    @Override
    public MfaChallengeResponseDto create(MfaChallengeRequestDto dto) {
        MfaChallenge entity = mfaChallengeMapper.toModel(dto);
        return mfaChallengeMapper.toResponse(mfaChallengeRepository.save(entity));
    }

    @Override
    public MfaChallengeResponseDto update(UUID id, MfaChallengeRequestDto dto) {
        MfaChallenge entity = findEntityById(id);
        mfaChallengeMapper.updateModel(dto, entity);
        return mfaChallengeMapper.toResponse(mfaChallengeRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        mfaChallengeRepository.delete(findEntityById(id));
    }

    private MfaChallenge findEntityById(UUID id) {
        return mfaChallengeRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("mfaChallenge.notfound", id));
    }
}