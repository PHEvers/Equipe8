package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DecisaoExecutivaResponseDto(
        UUID id,
        UUID unidadeNegocioId,
        UUID projetoId,
        UUID sobreposicaoId,
        UUID riscoId,
        UUID decididoPor,
        String tipoDecisao,
        String titulo,
        String justificativa,
        Boolean unidadesNotificadas,
        OffsetDateTime decididoEm
) {}