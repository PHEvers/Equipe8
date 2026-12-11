package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TarefaRequestDto(
        @NotNull UUID projetoId,
        UUID epicoId,
        UUID sprintId,
        UUID integracaoId,
        UUID tarefaPredecessoraId,
        @NotBlank @Size(max = 50) String codigo,
        @Size(max = 30) String wbs,
        @Size(max = 150) String identificadorExterno,
        @NotBlank @Size(max = 255) String titulo,
        String descricao,
        String resumoIa,
        @NotBlank @Size(max = 30) String status,
        @NotBlank @Size(max = 30) String tipo,
        @NotBlank @Size(max = 20) String prioridade,
        @Min(0) Integer storyPoints,
        @Min(0) Integer estimativaMinutos,
        @Min(0) Integer duracaoDiasUteis,
        LocalDate dataInicio,
        LocalDate dataPrevisao,
        LocalDate dataConclusao,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal percentualConclusao,
        Boolean bloqueada,
        String motivoBloqueio
) {}