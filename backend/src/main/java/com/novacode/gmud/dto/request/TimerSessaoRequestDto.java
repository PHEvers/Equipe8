package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TimerSessaoRequestDto(
        @NotNull UUID userId,
        @NotNull UUID tarefaId,
        OffsetDateTime iniciadoEm,
        OffsetDateTime finalizadoEm,
        @Min(0) Integer segundosTrabalhados,
        @NotBlank @Size(max = 20) String status,
        String descricao
) {}