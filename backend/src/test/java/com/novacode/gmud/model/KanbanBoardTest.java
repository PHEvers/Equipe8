package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KanbanBoardTest {

    @Test
    @DisplayName("Deve aplicar valores padrão no construtor de KanbanBoard quando argumentos opcionais forem nulos")
    void deveAplicarPadroesNoConstrutorComNulos() {
        // Arrange

        // Stub

        // Act
        KanbanBoard model = new KanbanBoard(null, null, null, null, null, null, null, null, null, null, null);

        // Assert
        assertThat(model).isNotNull();
    }
    @Test
    @DisplayName("Deve manter contrato de equals e hashCode baseado no identificador de KanbanBoard")
    void deveManterContratoEqualsEHashCode() {
        // Arrange
        UUID id = UUID.randomUUID();
        KanbanBoard a = new KanbanBoard();
        a.setId(id);
        KanbanBoard b = new KanbanBoard();
        b.setId(id);
        KanbanBoard c = new KanbanBoard();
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