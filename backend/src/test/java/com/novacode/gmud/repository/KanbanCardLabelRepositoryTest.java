package com.novacode.gmud.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.KanbanBoard;
import com.novacode.gmud.model.KanbanCardLabel;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class KanbanCardLabelRepositoryTest {

    @Autowired
    private KanbanCardLabelRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e buscar KanbanCardLabel por ID")
    void devePersistirEBuscarLabel() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);

        KanbanCardLabel label = new KanbanCardLabel();
        label.setBoard(board);
        label.setNome("URGENTE");
        label.setCor("#FF0000");

        // Stub

        // Act
        KanbanCardLabel saved = repository.saveAndFlush(label);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(KanbanCardLabel::getNome, KanbanCardLabel::getCor)
                .containsExactly("URGENTE", "#FF0000");
    }

    @Test
    @DisplayName("Deve filtrar labels do board via Specification")
    void deveFiltrarLabelsPorBoard() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);

        KanbanCardLabel l1 = new KanbanCardLabel();
        l1.setBoard(board);
        l1.setNome("BUG");
        repository.save(l1);

        KanbanCardLabel l2 = new KanbanCardLabel();
        l2.setBoard(board);
        l2.setNome("FEATURE");
        repository.saveAndFlush(l2);

        // Stub

        // Act
        var lista = repository.findAll((root, q, cb) -> cb.equal(root.get("board").get("id"), board.getId()));

        // Assert
        assertThat(lista).extracting(KanbanCardLabel::getNome).containsExactlyInAnyOrder("BUG", "FEATURE");
    }

    @Test
    @DisplayName("Deve impedir label duplicada no mesmo board")
    void deveImpedirLabelDuplicadaNoBoard() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);

        KanbanCardLabel l1 = new KanbanCardLabel();
        l1.setBoard(board);
        l1.setNome("DUP");
        repository.saveAndFlush(l1);

        KanbanCardLabel l2 = new KanbanCardLabel();
        l2.setBoard(board);
        l2.setNome("DUP");

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(l2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
