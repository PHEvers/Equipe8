package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record KanbanCardLabelRequestDto(
        @NotNull UUID boardId,
        @NotBlank @Size(max = 80) String nome,
        @Size(max = 20) String cor
) {}