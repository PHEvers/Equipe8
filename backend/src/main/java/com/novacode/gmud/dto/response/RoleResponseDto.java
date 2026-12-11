package com.novacode.gmud.dto.response;

import java.util.UUID;

public record RoleResponseDto(
        UUID id,
        String roleName,
        String description,
        Boolean enabled
) {}