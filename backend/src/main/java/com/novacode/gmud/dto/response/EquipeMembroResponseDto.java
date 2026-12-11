package com.novacode.gmud.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public record EquipeMembroResponseDto(
        UUID id,
        UUID equipeId,
        UUID userId,
        LocalDate dataEntrada,
        LocalDate dataSaida,
        Boolean ativo
) {}