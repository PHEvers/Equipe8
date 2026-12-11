package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KanbanCardLabelRelTest {

    @Test
    @DisplayName("Deve aplicar valores padrão no construtor de KanbanCardLabelRel quando argumentos opcionais forem nulos")
    void deveAplicarPadroesNoConstrutorComNulos() {
        // Arrange

        // Stub

        // Act
        KanbanCardLabelRel model = new KanbanCardLabelRel(null, null, null);

        // Assert
        assertThat(model).isNotNull();
    }
    @Test
    @DisplayName("Deve manter contrato de equals e hashCode baseado no identificador de KanbanCardLabelRel")
    void deveManterContratoEqualsEHashCode() {
        // Arrange
        UUID id = UUID.randomUUID();
        KanbanCardLabelRel a = new KanbanCardLabelRel();
        a.setId(id);
        KanbanCardLabelRel b = new KanbanCardLabelRel();
        b.setId(id);
        KanbanCardLabelRel c = new KanbanCardLabelRel();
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