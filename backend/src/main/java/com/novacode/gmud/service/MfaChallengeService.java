package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.request.MfaChallengeRequestDto;
import com.novacode.gmud.dto.response.MfaChallengeResponseDto;

public interface MfaChallengeService {

    Page<MfaChallengeResponseDto> findAll(Pageable pageable);

    Page<MfaChallengeResponseDto> findAll(
            Pageable pageable, UUID userId, String challengeType, Integer maxFailedAttempts);

    MfaChallengeResponseDto findById(UUID id);

    MfaChallengeResponseDto create(MfaChallengeRequestDto dto);

    MfaChallengeResponseDto update(UUID id, MfaChallengeRequestDto dto);

    void delete(UUID id);
}