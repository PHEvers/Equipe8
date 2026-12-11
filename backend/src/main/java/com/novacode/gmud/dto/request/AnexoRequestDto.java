package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record AnexoRequestDto(
        UUID tarefaId,
        UUID kanbanCardId,
        UUID timesheetItemId,
        @NotNull UUID enviadoPor,
        @NotBlank @Size(max = 40) String categoria,
        @NotBlank @Size(max = 255) String nomeArquivo,
        @NotBlank String urlArmazenamento,
        @Size(max = 120) String mimeType,
        @Min(0) Long tamanhoBytes,
        String descricao
) {}