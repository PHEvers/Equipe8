package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record KanbanCardComentarioRequestDto(
        @NotNull UUID cardId,
        @NotNull UUID userId,
        @NotBlank String comentario
) {}