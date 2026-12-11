package com.novacode.gmud.dto.response;

import java.util.UUID;

public record KanbanCardLabelRelResponseDto(
        UUID id,
        UUID cardId,
        UUID labelId
) {}