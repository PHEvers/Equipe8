package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.UUID;

public record SobreposicaoEscopoRequestDto(
        @NotNull UUID projetoOrigemId,
        @NotNull UUID projetoDestinoId,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal similaridadePct,
        @NotNull @Min(0) Integer entregaveisCompartilhados,
        @DecimalMin("0.00") BigDecimal horasEconomizadasEstimadas,
        @NotBlank String analiseIa,
        @Schema(allowableValues = {"DETECTADA", "EM_ANALISE", "CONSOLIDADA", "DESCARTADA"})
        @NotBlank @Size(max = 30) @Pattern(regexp = "^(DETECTADA|EM_ANALISE|CONSOLIDADA|DESCARTADA)$") String status
) {}
