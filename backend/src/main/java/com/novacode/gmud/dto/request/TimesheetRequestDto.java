package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TimesheetRequestDto(
        @NotNull UUID userId,
        @NotNull LocalDate periodoInicio,
        @NotNull LocalDate periodoFim,
        @Schema(allowableValues = {"DRAFT", "SUBMITTED", "APPROVED", "REJECTED"})
        @NotBlank @Size(max = 20) @Pattern(regexp = "^(DRAFT|SUBMITTED|APPROVED|REJECTED)$") String status,
        OffsetDateTime submetidoEm,
        UUID aprovadoPor,
        OffsetDateTime aprovadoEm,
        String observacaoAprovacao
) {}
