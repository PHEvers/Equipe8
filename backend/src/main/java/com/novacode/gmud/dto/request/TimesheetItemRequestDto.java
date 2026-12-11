package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
        @NotBlank @Size(max = 30) String atividade,
        @NotBlank @Size(max = 20) String tipoJornada,
        @NotBlank @Size(max = 20) String status,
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