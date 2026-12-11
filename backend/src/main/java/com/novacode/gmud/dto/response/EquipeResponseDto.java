package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EquipeResponseDto(
        UUID id,
        UUID unidadeNegocioId,
        String codigo,
        String nome,
        String descricao,
        Boolean ativo,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm
) {}