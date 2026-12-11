package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record KanbanCardRequestDto(
        @NotNull UUID boardId,
        @NotNull UUID colunaId,
        @NotNull UUID tarefaId,
        @NotNull @DecimalMin("0.00") BigDecimal posicao
) {}