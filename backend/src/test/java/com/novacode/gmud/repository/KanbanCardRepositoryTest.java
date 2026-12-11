package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.novacode.gmud.model.KanbanBoard;
import com.novacode.gmud.model.KanbanCard;
import com.novacode.gmud.model.KanbanColuna;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class KanbanCardRepositoryTest {

    @Autowired
    private KanbanCardRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar KanbanCard por ID")
    void devePersistirEConsultarKanbanCard() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna coluna = RepositoryTestFixtures.persistColuna(em, board, 1);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);

        KanbanCard card = new KanbanCard();
        card.setBoard(board);
        card.setColuna(coluna);
        card.setTarefa(tarefa);
        card.setPosicao(new BigDecimal("10.00"));
        card.setDataEntradaColuna(FIXED_NOW);
        card.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        KanbanCard saved = repository.saveAndFlush(card);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(KanbanCard::getPosicao)
                .isEqualTo(new BigDecimal("10.00"));
    }

    @Test
    @DisplayName("Deve filtrar cards por coluna ordenados por posição")
    void deveFiltrarCardsPorColuna() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna coluna = RepositoryTestFixtures.persistColuna(em, board, 1);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa t1 = RepositoryTestFixtures.persistTarefa(em, projeto);
        Tarefa t2 = RepositoryTestFixtures.persistTarefa(em, projeto);

        KanbanCard c2 = new KanbanCard();
        c2.setBoard(board);
        c2.setColuna(coluna);
        c2.setTarefa(t1);
        c2.setPosicao(new BigDecimal("2.00"));
        c2.setDataEntradaColuna(FIXED_NOW);
        c2.setCriadoEm(FIXED_NOW);
        repository.save(c2);

        KanbanCard c1 = new KanbanCard();
        c1.setBoard(board);
        c1.setColuna(coluna);
        c1.setTarefa(t2);
        c1.setPosicao(new BigDecimal("1.00"));
        c1.setDataEntradaColuna(FIXED_NOW);
        c1.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(c1);

        // Stub

        // Act
        var page = repository.findAll(
                (root, q, cb) -> cb.equal(root.get("coluna").get("id"), coluna.getId()),
                PageRequest.of(0, 10, Sort.by("posicao").ascending()));

        // Assert
        assertThat(page.getContent()).extracting(KanbanCard::getId).containsExactly(c1.getId(), c2.getId());
    }

    @Test
    @DisplayName("Deve rejeitar KanbanCard sem tarefa obrigatória")
    void deveRejeitarSemTarefaObrigatoria() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);
        KanbanColuna coluna = RepositoryTestFixtures.persistColuna(em, board, 1);

        KanbanCard invalido = new KanbanCard();
        invalido.setBoard(board);
        invalido.setColuna(coluna);
        invalido.setDataEntradaColuna(FIXED_NOW);
        invalido.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalido))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
