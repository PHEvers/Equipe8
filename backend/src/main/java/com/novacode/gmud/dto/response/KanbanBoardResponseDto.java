package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record KanbanBoardResponseDto(
        UUID id,
        UUID unidadeNegocioId,
        UUID equipeId,
        UUID projetoId,
        String codigo,
        String nome,
        String descricao,
        String tipo,
        Boolean ativo,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm
) {}