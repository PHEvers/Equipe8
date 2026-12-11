package com.novacode.gmud.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AuditLogResponseDto(
        UUID id,
        String actorUsername,
        String httpMethod,
        String requestPath,
        int responseStatus,
        Instant createdAt) {
}
