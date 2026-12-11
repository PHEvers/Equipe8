package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.UUID;

public record KanbanCardHistoricoRequestDto(
        @NotNull UUID cardId,
        UUID colunaOrigemId,
        @NotNull UUID colunaDestinoId,
        @NotNull UUID usuarioId,
        OffsetDateTime movimentadoEm,
        @Min(0) Integer tempoNaColunaMinutos
) {}