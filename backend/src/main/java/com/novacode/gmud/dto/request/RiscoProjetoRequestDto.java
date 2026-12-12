package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RiscoProjetoRequestDto(
        @NotNull UUID projetoId,
        @NotBlank @Size(max = 200) String titulo,
        @NotBlank String impacto,
        @NotBlank @Size(max = 50) String causaRaiz,
        String descricaoCausa,
        @NotBlank String acaoSugerida,
        @Schema(allowableValues = {"BAIXA", "MEDIA", "ALTA", "CRITICA"})
        @NotBlank @Size(max = 20) @Pattern(regexp = "^(BAIXA|MEDIA|ALTA|CRITICA)$") String severidade,
        @NotNull @Min(0) Integer diasParado,
        @Schema(allowableValues = {"ABERTO", "MITIGANDO", "RESOLVIDO", "ACEITO"})
        @NotBlank @Size(max = 30) @Pattern(regexp = "^(ABERTO|MITIGANDO|RESOLVIDO|ACEITO)$") String status,
        OffsetDateTime resolvidoEm
) {}
