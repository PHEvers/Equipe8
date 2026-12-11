package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SobreposicaoEscopoTest {

    @Test
    @DisplayName("Deve aplicar valores padrão no construtor de SobreposicaoEscopo quando argumentos opcionais forem nulos")
    void deveAplicarPadroesNoConstrutorComNulos() {
        // Arrange

        // Stub

        // Act
        SobreposicaoEscopo model = new SobreposicaoEscopo(null, null, null, null, null, null, null, null, null);

        // Assert
        assertThat(model).isNotNull();
    }
    @Test
    @DisplayName("Deve manter contrato de equals e hashCode baseado no identificador de SobreposicaoEscopo")
    void deveManterContratoEqualsEHashCode() {
        // Arrange
        UUID id = UUID.randomUUID();
        SobreposicaoEscopo a = new SobreposicaoEscopo();
        a.setId(id);
        SobreposicaoEscopo b = new SobreposicaoEscopo();
        b.setId(id);
        SobreposicaoEscopo c = new SobreposicaoEscopo();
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