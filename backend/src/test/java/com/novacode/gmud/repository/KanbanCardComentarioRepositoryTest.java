package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.KanbanBoard;
import com.novacode.gmud.model.KanbanCard;
import com.novacode.gmud.model.KanbanCardComentario;
import com.novacode.gmud.model.KanbanColuna;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class KanbanCardComentarioRepositoryTest {

    @Autowired
    private KanbanCardComentarioRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar KanbanCardComentario por ID")
    void devePersistirEConsultarComentario() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna coluna = RepositoryTestFixtures.persistColuna(em, board, 1);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        KanbanCard card = RepositoryTestFixtures.persistCard(em, board, coluna, tarefa);
        AppUser user = RepositoryTestFixtures.persistUser(em);

        KanbanCardComentario comentario = new KanbanCardComentario();
        comentario.setCard(card);
        comentario.setUser(user);
        comentario.setComentario("Revisão iniciada");
        comentario.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        KanbanCardComentario saved = repository.saveAndFlush(comentario);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(KanbanCardComentario::getComentario)
                .isEqualTo("Revisão iniciada");
    }

    @Test
    @DisplayName("Deve filtrar comentários por card e excluir comentário")
    void deveFiltrarEExcluirComentario() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna coluna = RepositoryTestFixtures.persistColuna(em, board, 1);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        KanbanCard card = RepositoryTestFixtures.persistCard(em, board, coluna, tarefa);
        AppUser user = RepositoryTestFixtures.persistUser(em);

        KanbanCardComentario c1 = new KanbanCardComentario();
        c1.setCard(card);
        c1.setUser(user);
        c1.setComentario("Primeiro");
        c1.setCriadoEm(FIXED_NOW);
        repository.save(c1);

        KanbanCardComentario c2 = new KanbanCardComentario();
        c2.setCard(card);
        c2.setUser(user);
        c2.setComentario("Segundo");
        c2.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(c2);

        // Stub

        // Act
        var lista = repository.findAll((root, q, cb) -> cb.equal(root.get("card").get("id"), card.getId()));
        repository.delete(c2);
        repository.flush();

        // Assert
        assertThat(lista).hasSize(2);
        assertThat(repository.existsById(c2.getId())).isFalse();
    }

    @Test
    @DisplayName("Deve rejeitar KanbanCardComentario sem texto obrigatório")
    void deveRejeitarSemTextoObrigatorio() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna coluna = RepositoryTestFixtures.persistColuna(em, board, 1);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        KanbanCard card = RepositoryTestFixtures.persistCard(em, board, coluna, tarefa);
        AppUser user = RepositoryTestFixtures.persistUser(em);

        KanbanCardComentario invalido = new KanbanCardComentario();
        invalido.setCard(card);
        invalido.setUser(user);
        invalido.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalido))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
