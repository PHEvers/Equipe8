package com.novacode.gmud.dto.response;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SprintResponseDto(
        UUID id,
        UUID unidadeNegocioId,
        UUID equipeId,
        String nome,
        String objetivo,
        LocalDate dataInicio,
        LocalDate dataFim,
        Integer capacidadePontos,
        String status,
        OffsetDateTime criadoEm
) {}