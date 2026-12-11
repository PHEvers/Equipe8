package com.novacode.gmud.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ContratoResponseDto(
        UUID id,
        UUID clienteId,
        String codigo,
        String nome,
        String centroCusto,
        String modeloCobranca,
        LocalDate dataInicio,
        LocalDate dataFim,
        BigDecimal horasContratadas,
        BigDecimal valorHora,
        BigDecimal valorTotalOrcado,
        String moeda,
        Boolean ativo,
        OffsetDateTime criadoEm
) {}