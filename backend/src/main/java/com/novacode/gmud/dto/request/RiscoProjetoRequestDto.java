package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RiscoProjetoRequestDto(
        @NotNull UUID projetoId,
        @NotBlank @Size(max = 200) String titulo,
        @NotBlank String impacto,
        @NotBlank @Size(max = 50) String causaRaiz,
        String descricaoCausa,
        @NotBlank String acaoSugerida,
        @NotBlank @Size(max = 20) String severidade,
        @NotNull @Min(0) Integer diasParado,
        @NotBlank @Size(max = 30) String status,
        OffsetDateTime resolvidoEm
) {}