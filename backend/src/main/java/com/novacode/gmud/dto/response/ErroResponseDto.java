package com.novacode.gmud.dto.response;

import java.time.Instant;

public record ErroResponseDto(
        Integer status, 
        String erro,
        String mensagem,        
        Instant dataHora
) {
}