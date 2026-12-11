package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PermissaoRequestDto(
        @NotBlank @Size(max = 100) String codigo,
        @Size(max = 255) String descricao,
        Boolean enabled
) {}