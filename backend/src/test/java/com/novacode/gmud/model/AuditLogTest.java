package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AuditLogTest {

    @Test
    @DisplayName("Deve preencher createdAt automaticamente quando nulo no onCreate")
    void devePreencherCreatedAtQuandoNulo() {
        // Arrange
        AuditLog log = new AuditLog();
        log.setActorUserId(UUID.randomUUID());
        log.setActorUsername("ana");
        log.setAction("CREATE");
        log.setSuccess(true);

        // Stub

        // Act
        log.onCreate();

        // Assert
        assertThat(log.getCreatedAt()).isNotNull();
        assertThat(log.isSuccess()).isTrue();
    }

    @Test
    @DisplayName("Deve preservar createdAt existente no onCreate")
    void devePreservarCreatedAtExistente() throws Exception {
        // Arrange
        AuditLog log = new AuditLog();
        Instant fixed = Instant.parse("2026-06-01T10:00:00Z");
        var field = AuditLog.class.getDeclaredField("createdAt");
        field.setAccessible(true);
        field.set(log, fixed);

        // Stub

        // Act
        log.onCreate();

        // Assert
        assertThat(log.getCreatedAt()).isEqualTo(fixed);
    }
}
