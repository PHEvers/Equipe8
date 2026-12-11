package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record IntegracaoResponseDto(
        UUID id,
        UUID unidadeNegocioId,
        UUID equipeId,
        String nome,
        String tipo,
        String sistema,
        String descricao,
        Boolean ativo,
        OffsetDateTime ultimaSincronizacao,
        OffsetDateTime criadoEm
) {}