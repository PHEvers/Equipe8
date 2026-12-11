package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record EpicoRequestDto(
        @NotNull UUID projetoId,
        @NotBlank @Size(max = 50) String codigo,
        @NotBlank @Size(max = 200) String nome,
        String descricao,
        Boolean ativo
) {}