package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UnidadeNegocioRequestDto(
        @NotBlank @Size(max = 50) String codigo,
        @NotBlank @Size(max = 150) String nome,
        @Size(max = 100) String cidadeUf,
        @Size(max = 50) String centroCustoPadrao,
        String descricao,
        Boolean ativo
) {}