package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record ClienteRequestDto(
        @NotBlank @Size(max = 50) String codigo,
        @NotBlank @Size(max = 200) String nome,
        @Size(max = 100) String segmento,
        @Size(max = 30) String documento,
        UUID responsavelContaId,
        Boolean ativo
) {}