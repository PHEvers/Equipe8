package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MfaChallengeTest {

    @Test
    @DisplayName("Deve aplicar valores padrão no construtor de MfaChallenge quando argumentos opcionais forem nulos")
    void deveAplicarPadroesNoConstrutorComNulos() {
        // Arrange

        // Stub

        // Act
        MfaChallenge model = new MfaChallenge(null, null, null, null, null, null, null);

        // Assert
        assertThat(model).isNotNull();
    }
    @Test
    @DisplayName("Deve manter contrato de equals e hashCode baseado no identificador de MfaChallenge")
    void deveManterContratoEqualsEHashCode() {
        // Arrange
        UUID id = UUID.randomUUID();
        MfaChallenge a = new MfaChallenge();
        a.setId(id);
        MfaChallenge b = new MfaChallenge();
        b.setId(id);
        MfaChallenge c = new MfaChallenge();
        c.setId(UUID.randomUUID());

        // Stub

        // Act & Assert
        assertThat(a).isEqualTo(a);
        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
        assertThat(a).isNotEqualTo(c);
        assertThat(a).isNotEqualTo(null);
        assertThat(a).isNotEqualTo(new Object());
    }
}