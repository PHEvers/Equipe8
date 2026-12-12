package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.UUID;

public record SprintRequestDto(
        @NotNull UUID unidadeNegocioId,
        UUID equipeId,
        @NotBlank @Size(max = 100) String nome,
        String objetivo,
        LocalDate dataInicio,
        LocalDate dataFim,
        @NotNull @Min(0) Integer capacidadePontos,
        @Schema(allowableValues = {"BACKLOG", "PLANEJADA", "EM_ANDAMENTO", "CONCLUIDA", "CANCELADA"})
        @NotBlank @Size(max = 30) @Pattern(regexp = "^(BACKLOG|PLANEJADA|EM_ANDAMENTO|CONCLUIDA|CANCELADA)$") String status
) {}
