package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record UserUnidadeNegocioRequestDto(
        @NotNull UUID userId,
        @NotNull UUID unidadeNegocioId,
        Boolean gestorUnidade
) {}