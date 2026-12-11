package com.novacode.gmud.dto.response;

import java.util.UUID;

public record UserUnidadeNegocioResponseDto(
        UUID userId,
        UUID unidadeNegocioId,
        Boolean gestorUnidade
) {}