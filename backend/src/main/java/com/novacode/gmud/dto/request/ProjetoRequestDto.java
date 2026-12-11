package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ProjetoRequestDto(
        @NotNull UUID unidadeNegocioId,
        UUID equipeId,
        UUID clienteId,
        UUID contratoId,
        UUID gestorId,
        @NotBlank @Size(max = 50) String codigo,
        @Size(max = 50) String centroCusto,
        @NotBlank @Size(max = 200) String nome,
        @Size(max = 255) String objetivoEstrategico,
        String descricao,
        @NotBlank @Size(max = 30) String status,
        @NotBlank @Size(max = 20) String prioridade,
        @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal alinhamentoEstrategicoPct,
        @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal percentualConclusao,
        @DecimalMin("0.00") BigDecimal orcamentoPrevisto,
        @DecimalMin("-100.00") @DecimalMax("100.00") BigDecimal margemPrevistaPct,
        Boolean emRisco,
        LocalDate dataInicio,
        LocalDate dataPrevisao,
        LocalDate dataConclusao,
        Boolean ativo
) {}