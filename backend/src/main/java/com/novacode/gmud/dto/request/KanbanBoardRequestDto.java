package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

public record KanbanBoardRequestDto(
        UUID unidadeNegocioId,
        UUID equipeId,
        UUID projetoId,
        @NotBlank @Size(max = 50) String codigo,
        @NotBlank @Size(max = 150) String nome,
        String descricao,
        @Schema(allowableValues = {"TEAM", "PROJECT", "SPRINT", "PERSONAL", "QA", "TESTER", "SUPPORT"})
        @NotBlank @Size(max = 30) @Pattern(regexp = "^(TEAM|PROJECT|SPRINT|PERSONAL|QA|TESTER|SUPPORT)$") String tipo,
        Boolean ativo
) {}
