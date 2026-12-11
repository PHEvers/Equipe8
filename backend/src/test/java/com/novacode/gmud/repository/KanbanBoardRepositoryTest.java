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

import com.novacode.gmud.model.Equipe;
import com.novacode.gmud.model.KanbanBoard;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class KanbanBoardRepositoryTest {

    @Autowired
    private KanbanBoardRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar KanbanBoard vinculado a equipe")
    void devePersistirEConsultarKanbanBoard() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Equipe equipe = RepositoryTestFixtures.persistEquipe(em, unidade);

        KanbanBoard board = new KanbanBoard();
        board.setUnidadeNegocio(unidade);
        board.setEquipe(equipe);
        board.setCodigo("BRD-CORE");
        board.setNome("Board Core");
        board.setTipo(KanbanBoard.TipoBoard.TEAM);
        board.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        KanbanBoard saved = repository.saveAndFlush(board);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(KanbanBoard::getCodigo, KanbanBoard::getTipo)
                .containsExactly("BRD-CORE", KanbanBoard.TipoBoard.TEAM);
    }

    @Test
    @DisplayName("Deve filtrar e paginar boards ativos via Specification")
    void deveFiltrarEPaginarBoards() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        KanbanBoard b1 = new KanbanBoard();
        b1.setUnidadeNegocio(unidade);
        b1.setCodigo("BRD-2");
        b1.setNome("Board 2");
        b1.setAtivo(true);
        b1.setCriadoEm(FIXED_NOW);
        repository.save(b1);

        KanbanBoard b2 = new KanbanBoard();
        b2.setUnidadeNegocio(unidade);
        b2.setCodigo("BRD-1");
        b2.setNome("Board 1");
        b2.setAtivo(true);
        b2.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(b2);

        // Stub

        // Act
        var page = repository.findAll(
                (root, q, cb) -> cb.isTrue(root.get("ativo")),
                PageRequest.of(0, 1, Sort.by("codigo").ascending()));

        // Assert
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(KanbanBoard::getCodigo).containsExactly("BRD-1");
    }

    @Test
    @DisplayName("Deve rejeitar KanbanBoard sem código obrigatório")
    void deveRejeitarSemCodigoObrigatorio() {
        // Arrange
        KanbanBoard invalido = new KanbanBoard();
        invalido.setNome("Sem código");
        invalido.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalido))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
