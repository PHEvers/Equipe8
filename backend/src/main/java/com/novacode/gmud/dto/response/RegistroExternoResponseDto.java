package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record RegistroExternoResponseDto(
        UUID id,
        UUID integracaoId,
        String tipoRegistro,
        String identificadorExterno,
        UUID tarefaId,
        String dadosOriginais,
        OffsetDateTime sincronizadoEm
) {}