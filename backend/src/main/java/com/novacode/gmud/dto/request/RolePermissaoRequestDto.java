package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record RolePermissaoRequestDto(
        @NotNull UUID roleId,
        @NotNull UUID permissaoId
) {}