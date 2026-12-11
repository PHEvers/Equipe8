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

import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class ProjetoRepositoryTest {

    @Autowired
    private ProjetoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar Projeto vinculado a UnidadeNegocio")
    void devePersistirEConsultarProjeto() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = new Projeto();
        projeto.setUnidadeNegocio(unidade);
        projeto.setCodigo("PRJ-GMUD");
        projeto.setNome("Modernização GMUD");
        projeto.setStatus(Projeto.StatusProjeto.EM_ANDAMENTO);
        projeto.setPrioridade(Projeto.PrioridadeProjeto.ALTA);
        projeto.setPercentualConclusao(new BigDecimal("35.00"));
        projeto.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        Projeto saved = repository.saveAndFlush(projeto);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Projeto::getCodigo, Projeto::getStatus, Projeto::getPrioridade)
                .containsExactly("PRJ-GMUD", Projeto.StatusProjeto.EM_ANDAMENTO, Projeto.PrioridadeProjeto.ALTA);
    }

    @Test
    @DisplayName("Deve filtrar projetos em risco via Specification e paginar")
    void deveFiltrarProjetosEmRisco() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto normal = new Projeto();
        normal.setUnidadeNegocio(unidade);
        normal.setCodigo("PRJ-OK");
        normal.setNome("Normal");
        normal.setEmRisco(false);
        normal.setCriadoEm(FIXED_NOW);
        repository.save(normal);

        Projeto emRisco = new Projeto();
        emRisco.setUnidadeNegocio(unidade);
        emRisco.setCodigo("PRJ-RISK");
        emRisco.setNome("Crítico");
        emRisco.setEmRisco(true);
        emRisco.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(emRisco);

        // Stub

        // Act
        var page = repository.findAll(
                (root, q, cb) -> cb.isTrue(root.get("emRisco")),
                PageRequest.of(0, 10, Sort.by("codigo").ascending()));

        // Assert
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent()).extracting(Projeto::getCodigo).containsExactly("PRJ-RISK");
    }

    @Test
    @DisplayName("Deve impedir código de projeto duplicado na mesma unidade")
    void deveImpedirCodigoDuplicadoNaUnidade() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto p1 = new Projeto();
        p1.setUnidadeNegocio(unidade);
        p1.setCodigo("PRJ-DUP");
        p1.setNome("Um");
        p1.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(p1);

        Projeto p2 = new Projeto();
        p2.setUnidadeNegocio(unidade);
        p2.setCodigo("PRJ-DUP");
        p2.setNome("Dois");
        p2.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(p2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
