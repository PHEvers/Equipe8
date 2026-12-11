package com.novacode.gmud.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

public record AppUserResponseDto(
        UUID id,
        String username,
        String email,
        String fullName,
        String cargoFuncao,
        UUID gestorId,
        BigDecimal capacidadeSemanalHoras,
        BigDecimal taxaHoraPadrao,
        Boolean enabled,
        Boolean mfaEnabled,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm,
        Set<String> roles,
        Set<String> permissoes
) {}