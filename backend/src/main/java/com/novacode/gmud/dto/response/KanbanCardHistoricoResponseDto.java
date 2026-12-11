package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record KanbanCardHistoricoResponseDto(
        UUID id,
        UUID cardId,
        UUID colunaOrigemId,
        UUID colunaDestinoId,
        UUID usuarioId,
        OffsetDateTime movimentadoEm,
        Integer tempoNaColunaMinutos
) {}