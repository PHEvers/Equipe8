package com.novacode.gmud.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record KanbanCardResponseDto(
        UUID id,
        UUID boardId,
        UUID colunaId,
        UUID tarefaId,
        BigDecimal posicao,
        OffsetDateTime dataEntradaColuna,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm
) {}