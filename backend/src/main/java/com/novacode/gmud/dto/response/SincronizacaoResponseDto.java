package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SincronizacaoResponseDto(
        UUID id,
        UUID integracaoId,
        String status,
        Integer registrosConsultados,
        Integer registrosImportados,
        Integer registrosAtualizados,
        Integer registrosComErro,
        OffsetDateTime inicio,
        OffsetDateTime fim,
        String detalhesErro,
        OffsetDateTime criadoEm
) {}