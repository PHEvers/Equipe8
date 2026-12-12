package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

public record TarefaResponsavelRequestDto(
        @NotNull UUID tarefaId,
        @NotNull UUID userId,
        @Schema(allowableValues = {"RESPONSAVEL", "QA_TESTER", "REVISOR"})
        @NotBlank @Size(max = 30) @Pattern(regexp = "^(RESPONSAVEL|QA_TESTER|REVISOR)$") String papelTarefa,
        Boolean responsavelPrincipal
) {}
