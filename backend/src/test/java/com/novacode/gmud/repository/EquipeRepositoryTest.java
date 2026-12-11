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
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class EquipeRepositoryTest {

    @Autowired
    private EquipeRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar Equipe vinculada a UnidadeNegocio")
    void devePersistirEConsultarEquipe() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Equipe equipe = new Equipe();
        equipe.setUnidadeNegocio(unidade);
        equipe.setCodigo("EQ-PLAT");
        equipe.setNome("Plataforma");
        equipe.setAtivo(true);
        equipe.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        Equipe saved = repository.saveAndFlush(equipe);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Equipe::getCodigo, Equipe::getNome)
                .containsExactly("EQ-PLAT", "Plataforma");
    }

    @Test
    @DisplayName("Deve filtrar e paginar equipes por unidade de negócio")
    void deveFiltrarEPaginarEquipes() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Equipe e1 = new Equipe();
        e1.setUnidadeNegocio(unidade);
        e1.setCodigo("EQ-02");
        e1.setNome("Beta");
        e1.setCriadoEm(FIXED_NOW);
        repository.save(e1);

        Equipe e2 = new Equipe();
        e2.setUnidadeNegocio(unidade);
        e2.setCodigo("EQ-01");
        e2.setNome("Alfa");
        e2.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(e2);

        // Stub

        // Act
        var page = repository.findAll(
                (root, q, cb) -> cb.equal(root.get("unidadeNegocio").get("id"), unidade.getId()),
                PageRequest.of(0, 1, Sort.by("codigo").ascending()));

        // Assert
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(Equipe::getCodigo).containsExactly("EQ-01");
    }

    @Test
    @DisplayName("Deve impedir código duplicado dentro da mesma unidade em Equipe")
    void deveImpedirCodigoDuplicadoNaMesmaUnidade() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Equipe e1 = new Equipe();
        e1.setUnidadeNegocio(unidade);
        e1.setCodigo("EQ-DUP");
        e1.setNome("Um");
        e1.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(e1);

        Equipe e2 = new Equipe();
        e2.setUnidadeNegocio(unidade);
        e2.setCodigo("EQ-DUP");
        e2.setNome("Dois");
        e2.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(e2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
