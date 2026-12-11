package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TimerSessaoResponseDto(
        UUID id,
        UUID userId,
        UUID tarefaId,
        OffsetDateTime iniciadoEm,
        OffsetDateTime finalizadoEm,
        Integer segundosTrabalhados,
        String status,
        String descricao,
        OffsetDateTime criadoEm
) {}