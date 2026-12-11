package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TimerPausaResponseDto(
        UUID id,
        UUID timerSessaoId,
        OffsetDateTime inicio,
        OffsetDateTime fim
) {}