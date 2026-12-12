package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContratoRequestDto(
        @NotNull UUID clienteId,
        @NotBlank @Size(max = 50) String codigo,
        @NotBlank @Size(max = 200) String nome,
        @Size(max = 50) String centroCusto,
        @Schema(allowableValues = {"TIME_MATERIAL", "FIXED_PRICE", "DEDICATED_TEAM"})
        @NotBlank @Size(max = 30) @Pattern(regexp = "^(TIME_MATERIAL|FIXED_PRICE|DEDICATED_TEAM)$") String modeloCobranca,
        @NotNull LocalDate dataInicio,
        LocalDate dataFim,
        @DecimalMin(value = "0.00") BigDecimal horasContratadas,
        @DecimalMin(value = "0.00") BigDecimal valorHora,
        @DecimalMin(value = "0.00") BigDecimal valorTotalOrcado,
        @Pattern(regexp = "^[A-Z]{3}$") @Size(min = 3, max = 3) String moeda,
        Boolean ativo
) {}
