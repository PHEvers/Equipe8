package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TimesheetItemRequestDto(
        @NotNull UUID timesheetId,
        UUID tarefaId,
        UUID projetoId,
        UUID contratoId,
        UUID alocacaoId,
        @NotNull UUID unidadeNegocioId,
        UUID timerSessaoId,
        @NotNull LocalDate dataTrabalho,
        LocalTime horaInicio,
        LocalTime horaFim,
        @NotNull @Min(0) Integer pausaMinutos,
        @Schema(allowableValues = {"DEVELOPMENT", "MEETING", "CODE_REVIEW", "TESTING", "SUPPORT", "RESEARCH", "PLANNING", "TRAINING", "OTHER"})
        @NotBlank @Size(max = 30) @Pattern(regexp = "^(DEVELOPMENT|MEETING|CODE_REVIEW|TESTING|SUPPORT|RESEARCH|PLANNING|TRAINING|OTHER)$") String atividade,
        @Schema(allowableValues = {"NORMAL", "HORA_EXTRA", "PLANTAO"})
        @NotBlank @Size(max = 20) @Pattern(regexp = "^(NORMAL|HORA_EXTRA|PLANTAO)$") String tipoJornada,
        @Schema(allowableValues = {"PENDING", "APPROVED", "REJECTED", "PAID"})
        @NotBlank @Size(max = 20) @Pattern(regexp = "^(PENDING|APPROVED|REJECTED|PAID)$") String status,
        @NotBlank String descricao,
        String observacoes,
        @NotNull @Min(1) Integer minutosTrabalhados,
        @NotNull @Min(0) Integer minutosNormais,
        @NotNull @Min(0) Integer minutosExtras,
        Boolean faturavel,
        Boolean pago,
        Boolean aprovado,
        UUID aprovadoPor,
        OffsetDateTime aprovadoEm,
        @DecimalMin("0.00") BigDecimal taxaHoraAplicada
) {}
