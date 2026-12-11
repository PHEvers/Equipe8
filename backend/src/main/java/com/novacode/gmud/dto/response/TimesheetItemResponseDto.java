package com.novacode.gmud.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TimesheetItemResponseDto(
        UUID id,
        UUID timesheetId,
        UUID tarefaId,
        UUID projetoId,
        UUID contratoId,
        UUID alocacaoId,
        UUID unidadeNegocioId,
        UUID timerSessaoId,
        LocalDate dataTrabalho,
        LocalTime horaInicio,
        LocalTime horaFim,
        Integer pausaMinutos,
        String atividade,
        String tipoJornada,
        String status,
        String descricao,
        String observacoes,
        Integer minutosTrabalhados,
        Integer minutosNormais,
        Integer minutosExtras,
        Boolean faturavel,
        Boolean pago,
        Boolean aprovado,
        UUID aprovadoPor,
        OffsetDateTime aprovadoEm,
        BigDecimal taxaHoraAplicada,
        BigDecimal valorBillable,
        OffsetDateTime criadoEm
) {}