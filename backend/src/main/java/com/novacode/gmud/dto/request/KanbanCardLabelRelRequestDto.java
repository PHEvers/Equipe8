package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record KanbanCardLabelRelRequestDto(
        @NotNull UUID cardId,
        @NotNull UUID labelId
) {}