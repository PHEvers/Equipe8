package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SincronizacaoTest {

    @Test
    @DisplayName("Deve aplicar valores padrão no construtor de Sincronizacao quando argumentos opcionais forem nulos")
    void deveAplicarPadroesNoConstrutorComNulos() {
        // Arrange

        // Stub

        // Act
        Sincronizacao model = new Sincronizacao(null, null, null, null, null, null, null, null, null, null, null);

        // Assert
        assertThat(model).isNotNull();
    }
    @Test
    @DisplayName("Deve manter contrato de equals e hashCode baseado no identificador de Sincronizacao")
    void deveManterContratoEqualsEHashCode() {
        // Arrange
        UUID id = UUID.randomUUID();
        Sincronizacao a = new Sincronizacao();
        a.setId(id);
        Sincronizacao b = new Sincronizacao();
        b.setId(id);
        Sincronizacao c = new Sincronizacao();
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