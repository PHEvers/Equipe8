package com.novacode.gmud.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TarefaResponseDto(
        UUID id,
        UUID projetoId,
        UUID epicoId,
        UUID sprintId,
        UUID integracaoId,
        UUID tarefaPredecessoraId,
        String codigo,
        String wbs,
        String identificadorExterno,
        String titulo,
        String descricao,
        String resumoIa,
        String status,
        String tipo,
        String prioridade,
        Integer storyPoints,
        Integer estimativaMinutos,
        Integer duracaoDiasUteis,
        LocalDate dataInicio,
        LocalDate dataPrevisao,
        LocalDate dataConclusao,
        BigDecimal percentualConclusao,
        Boolean bloqueada,
        String motivoBloqueio,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm
) {}