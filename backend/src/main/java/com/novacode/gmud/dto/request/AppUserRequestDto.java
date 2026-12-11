package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

public record AppUserRequestDto(
        @NotBlank @Size(max = 255) String username,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(min = 6, max = 255) String password,
        @NotBlank @Size(max = 255) String fullName,
        @Size(max = 120) String cargoFuncao,
        UUID gestorId,
        @DecimalMin(value = "0.01", inclusive = true) BigDecimal capacidadeSemanalHoras,
        @DecimalMin(value = "0.00", inclusive = true) BigDecimal taxaHoraPadrao,
        Boolean enabled,
        Boolean mfaEnabled,
        Set<UUID> roleIds
) {}