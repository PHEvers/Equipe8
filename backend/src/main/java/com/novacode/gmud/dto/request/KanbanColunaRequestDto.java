package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

public record KanbanColunaRequestDto(
        @NotNull UUID boardId,
        @Size(max = 50) String codigo,
        @NotBlank @Size(max = 100) String nome,
        @Schema(allowableValues = {"BACKLOG", "TODO", "IN_PROGRESS", "REVIEW", "TESTING", "BLOCKED", "DONE", "CANCELLED"})
        @NotBlank @Size(max = 30) @Pattern(regexp = "^(BACKLOG|TODO|IN_PROGRESS|REVIEW|TESTING|BLOCKED|DONE|CANCELLED)$") String categoria,
        @Schema(allowableValues = {"ENTRADA", "TRABALHO", "SAIDA"})
        @NotBlank @Size(max = 20) @Pattern(regexp = "^(ENTRADA|TRABALHO|SAIDA)$") String tipoColuna,
        @NotNull @Min(0) Integer posicao,
        @Min(1) Integer limiteWip,
        String descricao,
        @Size(max = 20) String cor,
        Boolean ativo
) {}
