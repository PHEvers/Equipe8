package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record KanbanColunaResponseDto(
        UUID id,
        UUID boardId,
        String codigo,
        String nome,
        String categoria,
        String tipoColuna,
        Integer posicao,
        Integer limiteWip,
        String descricao,
        String cor,
        Boolean ativo,
        OffsetDateTime criadoEm
) {}