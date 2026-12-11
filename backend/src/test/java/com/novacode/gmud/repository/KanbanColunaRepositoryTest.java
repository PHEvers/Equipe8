package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.novacode.gmud.model.KanbanBoard;
import com.novacode.gmud.model.KanbanColuna;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class KanbanColunaRepositoryTest {

    @Autowired
    private KanbanColunaRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e buscar KanbanColuna por ID")
    void devePersistirEBuscarKanbanColuna() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);

        KanbanColuna coluna = new KanbanColuna();
        coluna.setBoard(board);
        coluna.setCodigo("DOING");
        coluna.setNome("Em Execução");
        coluna.setCategoria(KanbanColuna.CategoriaColuna.IN_PROGRESS);
        coluna.setTipoColuna(KanbanColuna.TipoColuna.TRABALHO);
        coluna.setPosicao(2);
        coluna.setLimiteWip(5);
        coluna.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        KanbanColuna saved = repository.saveAndFlush(coluna);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(KanbanColuna::getCodigo, KanbanColuna::getCategoria, KanbanColuna::getLimiteWip)
                .containsExactly("DOING", KanbanColuna.CategoriaColuna.IN_PROGRESS, 5);
    }

    @Test
    @DisplayName("Deve listar colunas do board ordenadas por posição")
    void deveListarColunasOrdenadasPorPosicao() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);

        KanbanColuna c2 = new KanbanColuna();
        c2.setBoard(board);
        c2.setCodigo("DONE");
        c2.setNome("Concluído");
        c2.setCategoria(KanbanColuna.CategoriaColuna.DONE);
        c2.setPosicao(2);
        c2.setCriadoEm(FIXED_NOW);
        repository.save(c2);

        KanbanColuna c1 = new KanbanColuna();
        c1.setBoard(board);
        c1.setCodigo("TODO");
        c1.setNome("A Fazer");
        c1.setCategoria(KanbanColuna.CategoriaColuna.TODO);
        c1.setPosicao(1);
        c1.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(c1);

        // Stub

        // Act
        var page = repository.findAll(
                (root, q, cb) -> cb.equal(root.get("board").get("id"), board.getId()),
                PageRequest.of(0, 10, Sort.by("posicao").ascending()));

        // Assert
        assertThat(page.getContent()).extracting(KanbanColuna::getCodigo).containsExactly("TODO", "DONE");
    }

    @Test
    @DisplayName("Deve rejeitar KanbanColuna sem categoria obrigatória")
    void deveRejeitarSemCategoriaObrigatoria() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard board = RepositoryTestFixtures.persistBoard(em, unidade);

        KanbanColuna invalida = new KanbanColuna();
        invalida.setBoard(board);
        invalida.setNome("Sem Categoria");
        invalida.setPosicao(1);
        invalida.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalida))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
