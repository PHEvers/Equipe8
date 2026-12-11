package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.Equipe;
import com.novacode.gmud.model.Sprint;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class SprintRepositoryTest {

    @Autowired
    private SprintRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar Sprint com equipe opcional")
    void devePersistirEConsultarSprint() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Equipe equipe = RepositoryTestFixtures.persistEquipe(em, unidade);

        Sprint sprint = new Sprint();
        sprint.setUnidadeNegocio(unidade);
        sprint.setEquipe(equipe);
        sprint.setNome("Sprint 24");
        sprint.setDataInicio(LocalDate.of(2026, 6, 1));
        sprint.setDataFim(LocalDate.of(2026, 6, 14));
        sprint.setCapacidadePontos(42);
        sprint.setStatus(Sprint.StatusSprint.EM_ANDAMENTO);
        sprint.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        Sprint saved = repository.saveAndFlush(sprint);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Sprint::getNome, Sprint::getStatus, Sprint::getCapacidadePontos)
                .containsExactly("Sprint 24", Sprint.StatusSprint.EM_ANDAMENTO, 42);
    }

    @Test
    @DisplayName("Deve filtrar sprints por status via Specification")
    void deveFiltrarSprintsPorStatus() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Sprint planejada = new Sprint();
        planejada.setUnidadeNegocio(unidade);
        planejada.setNome("Sprint Planejada");
        planejada.setStatus(Sprint.StatusSprint.PLANEJADA);
        planejada.setCriadoEm(FIXED_NOW);
        repository.save(planejada);

        Sprint concluida = new Sprint();
        concluida.setUnidadeNegocio(unidade);
        concluida.setNome("Sprint Concluída");
        concluida.setStatus(Sprint.StatusSprint.CONCLUIDA);
        concluida.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(concluida);

        // Stub

        // Act
        var encontradas = repository.findAll((root, q, cb) -> cb.equal(root.get("status"), Sprint.StatusSprint.CONCLUIDA));

        // Assert
        assertThat(encontradas).extracting(Sprint::getNome).containsExactly("Sprint Concluída");
    }

    @Test
    @DisplayName("Deve impedir nome de sprint duplicado na mesma unidade")
    void deveImpedirNomeDuplicadoNaUnidade() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Sprint s1 = new Sprint();
        s1.setUnidadeNegocio(unidade);
        s1.setNome("Sprint Unica");
        s1.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(s1);

        Sprint s2 = new Sprint();
        s2.setUnidadeNegocio(unidade);
        s2.setNome("Sprint Unica");
        s2.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(s2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
