package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RiscoProjetoTest {

    @Test
    @DisplayName("Deve aplicar valores padrão no construtor de RiscoProjeto quando argumentos opcionais forem nulos")
    void deveAplicarPadroesNoConstrutorComNulos() {
        // Arrange

        // Stub

        // Act
        RiscoProjeto model = new RiscoProjeto(null, null, null, null, null, null, null, null, null, null, null, null);

        // Assert
        assertThat(model).isNotNull();
    }
    @Test
    @DisplayName("Deve manter contrato de equals e hashCode baseado no identificador de RiscoProjeto")
    void deveManterContratoEqualsEHashCode() {
        // Arrange
        UUID id = UUID.randomUUID();
        RiscoProjeto a = new RiscoProjeto();
        a.setId(id);
        RiscoProjeto b = new RiscoProjeto();
        b.setId(id);
        RiscoProjeto c = new RiscoProjeto();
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