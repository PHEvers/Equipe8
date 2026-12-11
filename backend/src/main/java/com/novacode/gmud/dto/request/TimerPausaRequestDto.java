package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TimerPausaRequestDto(
        @NotNull UUID timerSessaoId,
        @NotNull OffsetDateTime inicio,
        OffsetDateTime fim
) {}