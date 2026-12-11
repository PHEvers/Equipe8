package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.UUID;

public record MfaChallengeRequestDto(
        @NotNull UUID userId,
        @NotBlank @Size(max = 64) String tokenHash,
        @NotBlank @Size(max = 16) String challengeType,
        @NotNull OffsetDateTime expiresAt
) {}