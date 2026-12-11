package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record RiscoProjetoResponseDto(
        UUID id,
        UUID projetoId,
        String titulo,
        String impacto,
        String causaRaiz,
        String descricaoCausa,
        String acaoSugerida,
        String severidade,
        Integer diasParado,
        String status,
        OffsetDateTime identificadoEm,
        OffsetDateTime resolvidoEm
) {}