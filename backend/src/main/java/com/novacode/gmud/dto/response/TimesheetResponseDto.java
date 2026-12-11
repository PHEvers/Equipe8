package com.novacode.gmud.dto.response;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TimesheetResponseDto(
        UUID id,
        UUID userId,
        LocalDate periodoInicio,
        LocalDate periodoFim,
        String status,
        OffsetDateTime submetidoEm,
        UUID aprovadoPor,
        OffsetDateTime aprovadoEm,
        String observacaoAprovacao,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm
) {}