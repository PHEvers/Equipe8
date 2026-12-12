package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SincronizacaoRequestDto(
        @NotNull UUID integracaoId,
        @Schema(allowableValues = {"PENDENTE", "EM_ANDAMENTO", "CONCLUIDA", "ERRO"})
        @NotBlank @Size(max = 30) @Pattern(regexp = "^(PENDENTE|EM_ANDAMENTO|CONCLUIDA|ERRO)$") String status,
        @Min(0) Integer registrosConsultados,
        @Min(0) Integer registrosImportados,
        @Min(0) Integer registrosAtualizados,
        @Min(0) Integer registrosComErro,
        OffsetDateTime inicio,
        OffsetDateTime fim,
        String detalhesErro
) {}
