package com.novacode.gmud.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AlocacaoProfissionalResponseDto(
        UUID id,
        UUID userId,
        UUID contratoId,
        UUID projetoId,
        LocalDate dataInicio,
        LocalDate dataFim,
        BigDecimal percentualAlocacao,
        BigDecimal horasSemanais,
        BigDecimal valorHora,
        Boolean faturavel,
        Boolean ativo,
        OffsetDateTime criadoEm
) {}