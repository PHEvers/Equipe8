package com.novacode.gmud.dto.response;

import java.util.UUID;

public record RolePermissaoResponseDto(
        UUID roleId,
        UUID permissaoId
) {}