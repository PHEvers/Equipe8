package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.UUID;

public record IntegracaoRequestDto(
        UUID unidadeNegocioId,
        UUID equipeId,
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 50) String tipo,
        @NotBlank @Size(max = 50) String sistema,
        String descricao,
        Boolean ativo,
        OffsetDateTime ultimaSincronizacao
) {}