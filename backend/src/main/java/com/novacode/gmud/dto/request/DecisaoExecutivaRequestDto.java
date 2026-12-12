package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import com.novacode.gmud.validation.ExactlyOneDecisionScope;
import io.swagger.v3.oas.annotations.media.Schema;

@ExactlyOneDecisionScope
@Schema(description = "Informe exatamente um dos campos unidadeNegocioId, projetoId, sobreposicaoId ou riscoId.")
public record DecisaoExecutivaRequestDto(
        UUID unidadeNegocioId,
        UUID projetoId,
        UUID sobreposicaoId,
        UUID riscoId,
        @NotNull UUID decididoPor,
        @NotBlank @Size(max = 40) String tipoDecisao,
        @NotBlank @Size(max = 200) String titulo,
        String justificativa,
        Boolean unidadesNotificadas
) {}
