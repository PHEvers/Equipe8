package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AlocacaoProfissionalRequestDto(
        @NotNull UUID userId,
        @NotNull UUID contratoId,
        UUID projetoId,
        @NotNull LocalDate dataInicio,
        LocalDate dataFim,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal percentualAlocacao,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) BigDecimal horasSemanais,
        @DecimalMin("0.00") BigDecimal valorHora,
        Boolean faturavel,
        Boolean ativo
) {}