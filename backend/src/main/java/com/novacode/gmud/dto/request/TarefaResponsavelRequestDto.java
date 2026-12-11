package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record TarefaResponsavelRequestDto(
        @NotNull UUID tarefaId,
        @NotNull UUID userId,
        @NotBlank @Size(max = 30) String papelTarefa,
        Boolean responsavelPrincipal
) {}