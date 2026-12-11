package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record RegistroExternoRequestDto(
        @NotNull UUID integracaoId,
        @NotBlank @Size(max = 50) String tipoRegistro,
        @NotBlank @Size(max = 150) String identificadorExterno,
        UUID tarefaId,
        @NotBlank String dadosOriginais
) {}