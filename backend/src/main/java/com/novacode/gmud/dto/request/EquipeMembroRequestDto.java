package com.novacode.gmud.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record EquipeMembroRequestDto(
        @NotNull UUID equipeId,
        @NotNull UUID userId,
        LocalDate dataEntrada,
        LocalDate dataSaida,
        Boolean ativo
) {}