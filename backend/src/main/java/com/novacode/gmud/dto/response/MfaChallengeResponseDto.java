package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MfaChallengeResponseDto(
        UUID id,
        UUID userId,
        String challengeType,
        OffsetDateTime expiresAt,
        Integer failedAttempts,
        OffsetDateTime createdAt
) {}