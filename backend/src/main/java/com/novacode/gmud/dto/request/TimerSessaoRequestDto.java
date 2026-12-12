package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TimerSessaoRequestDto(
        @NotNull UUID userId,
        @NotNull UUID tarefaId,
        OffsetDateTime iniciadoEm,
        OffsetDateTime finalizadoEm,
        @Min(0) Integer segundosTrabalhados,
        @Schema(allowableValues = {"RUNNING", "PAUSED", "STOPPED"})
        @NotBlank @Size(max = 20) @Pattern(regexp = "^(RUNNING|PAUSED|STOPPED)$") String status,
        String descricao
) {}
