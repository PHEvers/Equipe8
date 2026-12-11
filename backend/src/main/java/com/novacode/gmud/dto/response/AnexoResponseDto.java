package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AnexoResponseDto(
        UUID id,
        UUID tarefaId,
        UUID kanbanCardId,
        UUID timesheetItemId,
        UUID enviadoPor,
        String categoria,
        String nomeArquivo,
        String urlArmazenamento,
        String mimeType,
        Long tamanhoBytes,
        String descricao,
        OffsetDateTime criadoEm
) {}