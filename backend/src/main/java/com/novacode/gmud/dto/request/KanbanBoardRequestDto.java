package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record KanbanBoardRequestDto(
        UUID unidadeNegocioId,
        UUID equipeId,
        UUID projetoId,
        @NotBlank @Size(max = 50) String codigo,
        @NotBlank @Size(max = 150) String nome,
        String descricao,
        @NotBlank @Size(max = 30) String tipo,
        Boolean ativo
) {}