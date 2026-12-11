package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TimesheetRequestDto(
        @NotNull UUID userId,
        @NotNull LocalDate periodoInicio,
        @NotNull LocalDate periodoFim,
        @NotBlank @Size(max = 20) String status,
        OffsetDateTime submetidoEm,
        UUID aprovadoPor,
        OffsetDateTime aprovadoEm,
        String observacaoAprovacao
) {}