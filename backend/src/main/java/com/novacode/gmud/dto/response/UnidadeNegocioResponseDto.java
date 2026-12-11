package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UnidadeNegocioResponseDto(
        UUID id,
        String codigo,
        String nome,
        String cidadeUf,
        String centroCustoPadrao,
        String descricao,
        Boolean ativo,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm
) {}