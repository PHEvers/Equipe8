package com.novacode.gmud.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ProjetoResponseDto(
        UUID id,
        UUID unidadeNegocioId,
        UUID equipeId,
        UUID clienteId,
        UUID contratoId,
        UUID gestorId,
        String codigo,
        String centroCusto,
        String nome,
        String objetivoEstrategico,
        String descricao,
        String status,
        String prioridade,
        BigDecimal alinhamentoEstrategicoPct,
        BigDecimal percentualConclusao,
        BigDecimal orcamentoPrevisto,
        BigDecimal margemPrevistaPct,
        Boolean emRisco,
        LocalDate dataInicio,
        LocalDate dataPrevisao,
        LocalDate dataConclusao,
        Boolean ativo,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm
) {}