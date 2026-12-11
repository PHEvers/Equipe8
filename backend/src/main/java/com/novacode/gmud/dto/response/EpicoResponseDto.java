package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EpicoResponseDto(
        UUID id,
        UUID projetoId,
        String codigo,
        String nome,
        String descricao,
        Boolean ativo,
        OffsetDateTime criadoEm
) {}