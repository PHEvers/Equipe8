package com.novacode.gmud.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SobreposicaoEscopoResponseDto(
        UUID id,
        UUID projetoOrigemId,
        UUID projetoDestinoId,
        BigDecimal similaridadePct,
        Integer entregaveisCompartilhados,
        BigDecimal horasEconomizadasEstimadas,
        String analiseIa,
        String status,
        OffsetDateTime detectadoEm
) {}