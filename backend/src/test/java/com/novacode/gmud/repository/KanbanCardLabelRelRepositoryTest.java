package com.novacode.gmud.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.KanbanBoard;
import com.novacode.gmud.model.KanbanCard;
import com.novacode.gmud.model.KanbanCardLabel;
import com.novacode.gmud.model.KanbanCardLabelRel;
import com.novacode.gmud.model.KanbanColuna;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class KanbanCardLabelRelRepositoryTest {

    @Autowired
    private KanbanCardLabelRelRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e buscar KanbanCardLabelRel por ID")
    void devePersistirEBuscarRelacao() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna coluna = RepositoryTestFixtures.persistColuna(em, board, 1);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        KanbanCard card = RepositoryTestFixtures.persistCard(em, board, coluna, tarefa);
        KanbanCardLabel label = RepositoryTestFixtures.persistLabel(em, board);

        KanbanCardLabelRel rel = new KanbanCardLabelRel();
        rel.setCard(card);
        rel.setLabel(label);

        // Stub

        // Act
        KanbanCardLabelRel saved = repository.saveAndFlush(rel);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId())).isPresent();
    }

    @Test
    @DisplayName("Deve filtrar relações por card e excluir vínculo")
    void deveFiltrarEExcluirVinculo() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna coluna = RepositoryTestFixtures.persistColuna(em, board, 1);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        KanbanCard card = RepositoryTestFixtures.persistCard(em, board, coluna, tarefa);
        KanbanCardLabel label = RepositoryTestFixtures.persistLabel(em, board);

        KanbanCardLabelRel rel = new KanbanCardLabelRel();
        rel.setCard(card);
        rel.setLabel(label);
        repository.saveAndFlush(rel);

        // Stub

        // Act
        var lista = repository.findAll((root, q, cb) -> cb.equal(root.get("card").get("id"), card.getId()));
        repository.delete(rel);
        repository.flush();

        // Assert
        assertThat(lista).hasSize(1);
        assertThat(repository.existsById(rel.getId())).isFalse();
    }

    @Test
    @DisplayName("Deve impedir associação duplicada da mesma label ao mesmo card")
    void deveImpedirAssociacaoDuplicada() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna coluna = RepositoryTestFixtures.persistColuna(em, board, 1);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        KanbanCard card = RepositoryTestFixtures.persistCard(em, board, coluna, tarefa);
        KanbanCardLabel label = RepositoryTestFixtures.persistLabel(em, board);

        KanbanCardLabelRel r1 = new KanbanCardLabelRel();
        r1.setCard(card);
        r1.setLabel(label);
        repository.saveAndFlush(r1);

        KanbanCardLabelRel r2 = new KanbanCardLabelRel();
        r2.setCard(card);
        r2.setLabel(label);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(r2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
