package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ClienteResponseDto(
        UUID id,
        String codigo,
        String nome,
        String segmento,
        String documento,
        UUID responsavelContaId,
        Boolean ativo,
        OffsetDateTime criadoEm
) {}