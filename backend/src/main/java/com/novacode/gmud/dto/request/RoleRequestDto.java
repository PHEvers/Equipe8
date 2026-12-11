package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoleRequestDto(
        @NotBlank @Size(max = 255) String roleName,
        @Size(max = 255) String description,
        Boolean enabled
) {}