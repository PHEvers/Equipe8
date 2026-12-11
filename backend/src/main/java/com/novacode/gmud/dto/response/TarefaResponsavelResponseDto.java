package com.novacode.gmud.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TarefaResponsavelResponseDto(
        UUID id,
        UUID tarefaId,
        UUID userId,
        String papelTarefa,
        Boolean responsavelPrincipal,
        OffsetDateTime atribuidoEm
) {}