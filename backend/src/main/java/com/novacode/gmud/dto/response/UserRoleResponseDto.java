package com.novacode.gmud.dto.response;

import java.util.UUID;

public record UserRoleResponseDto(
        UUID userId,
        UUID roleId
) {}