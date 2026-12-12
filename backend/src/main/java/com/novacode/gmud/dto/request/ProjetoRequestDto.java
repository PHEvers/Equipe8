package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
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
        @Schema(allowableValues = {"PLANEJADO", "EM_ANDAMENTO", "PAUSADO", "CONCLUIDO", "CANCELADO"})
        @NotBlank @Size(max = 30) @Pattern(regexp = "^(PLANEJADO|EM_ANDAMENTO|PAUSADO|CONCLUIDO|CANCELADO)$") String status,
        @Schema(allowableValues = {"BAIXA", "MEDIA", "ALTA", "CRITICA"})
        @NotBlank @Size(max = 20) @Pattern(regexp = "^(BAIXA|MEDIA|ALTA|CRITICA)$") String prioridade,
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
