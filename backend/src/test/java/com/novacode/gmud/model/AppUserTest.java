package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AppUserTest {

    @Test
    @DisplayName("Deve aplicar padrões de capacidade, enabled e mfaEnabled quando nulos no construtor")
    void deveAplicarPadroesQuandoNulosNoConstrutor() {
        // Arrange
        UUID id = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneOffset.UTC);

        // Stub

        // Act
        AppUser user = new AppUser(
                id, "joao", "joao@gmud.local", "hash", "João",
                "Dev", null, null, null, null, null,
                null, null, now, null);

        // Assert
        assertThat(user.getId()).isEqualTo(id);
        assertThat(user.getCapacidadeSemanalHoras()).isEqualByComparingTo("40.00");
        assertThat(user.getEnabled()).isTrue();
        assertThat(user.getMfaEnabled()).isFalse();
    }

    @Test
    @DisplayName("Deve preservar valores explícitos informados no construtor e setters")
    void devePreservarValoresExplicitos() {
        // Arrange
        UUID id = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneOffset.UTC);

        // Stub

        // Act
        AppUser user = new AppUser(
                id, "maria", "maria@gmud.local", "hash", "Maria",
                "Tech Lead", null, new BigDecimal("36.00"), new BigDecimal("150.00"),
                false, true, "secret", 5L, now, now);

        // Assert
        assertThat(user.getCapacidadeSemanalHoras()).isEqualByComparingTo("36.00");
        assertThat(user.getEnabled()).isFalse();
        assertThat(user.getMfaEnabled()).isTrue();
        assertThat(user.getTotpSecretEncrypted()).isEqualTo("secret");
        assertThat(user.getMfaLastAcceptedTimeStep()).isEqualTo(5L);
    }
}
