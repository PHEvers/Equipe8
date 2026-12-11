package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record KanbanCardComentarioResponseDto(
        UUID id,
        UUID cardId,
        UUID userId,
        String comentario,
        OffsetDateTime criadoEm
) {}