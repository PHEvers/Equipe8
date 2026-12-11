package com.novacode.gmud.dto.response;

import java.util.UUID;

public record PermissaoResponseDto(
        UUID id,
        String codigo,
        String descricao,
        Boolean enabled
) {}