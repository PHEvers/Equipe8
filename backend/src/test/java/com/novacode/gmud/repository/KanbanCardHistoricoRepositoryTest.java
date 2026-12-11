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
import com.novacode.gmud.model.KanbanCardHistorico;
import com.novacode.gmud.model.KanbanColuna;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class KanbanCardHistoricoRepositoryTest {

    @Autowired
    private KanbanCardHistoricoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar KanbanCardHistorico por ID")
    void devePersistirEConsultarHistorico() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna origem = RepositoryTestFixtures.persistColuna(em, board, 1);
        KanbanColuna destino = RepositoryTestFixtures.persistColuna(em, board, 2);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        KanbanCard card = RepositoryTestFixtures.persistCard(em, board, destino, tarefa);
        AppUser usuario = RepositoryTestFixtures.persistUser(em);

        KanbanCardHistorico historico = new KanbanCardHistorico();
        historico.setCard(card);
        historico.setColunaOrigem(origem);
        historico.setColunaDestino(destino);
        historico.setUsuario(usuario);
        historico.setMovimentadoEm(FIXED_NOW);
        historico.setTempoNaColunaMinutos(45);

        // Stub

        // Act
        KanbanCardHistorico saved = repository.saveAndFlush(historico);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(KanbanCardHistorico::getTempoNaColunaMinutos)
                .isEqualTo(45);
    }

    @Test
    @DisplayName("Deve filtrar histórico por card via Specification")
    void deveFiltrarHistoricoPorCard() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna coluna = RepositoryTestFixtures.persistColuna(em, board, 1);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        KanbanCard card = RepositoryTestFixtures.persistCard(em, board, coluna, tarefa);
        AppUser usuario = RepositoryTestFixtures.persistUser(em);

        KanbanCardHistorico h1 = new KanbanCardHistorico();
        h1.setCard(card);
        h1.setColunaDestino(coluna);
        h1.setUsuario(usuario);
        h1.setMovimentadoEm(FIXED_NOW);
        repository.saveAndFlush(h1);

        // Stub

        // Act
        var lista = repository.findAll((root, q, cb) -> cb.equal(root.get("card").get("id"), card.getId()));

        // Assert
        assertThat(lista).extracting(KanbanCardHistorico::getId).containsExactly(h1.getId());
    }

    @Test
    @DisplayName("Deve rejeitar KanbanCardHistorico sem colunaDestino obrigatória")
    void deveRejeitarSemColunaDestino() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna coluna = RepositoryTestFixtures.persistColuna(em, board, 1);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        KanbanCard card = RepositoryTestFixtures.persistCard(em, board, coluna, tarefa);
        AppUser usuario = RepositoryTestFixtures.persistUser(em);

        KanbanCardHistorico invalido = new KanbanCardHistorico();
        invalido.setCard(card);
        invalido.setUsuario(usuario);
        invalido.setMovimentadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalido))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
