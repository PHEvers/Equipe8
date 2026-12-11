package com.novacode.gmud.dto.response;

import java.util.UUID;

public record KanbanCardLabelResponseDto(
        UUID id,
        UUID boardId,
        String nome,
        String cor
) {}