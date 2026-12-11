package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record KanbanColunaRequestDto(
        @NotNull UUID boardId,
        @Size(max = 50) String codigo,
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Size(max = 30) String categoria,
        @NotBlank @Size(max = 20) String tipoColuna,
        @NotNull @Min(0) Integer posicao,
        @Min(1) Integer limiteWip,
        String descricao,
        @Size(max = 20) String cor,
        Boolean ativo
) {}