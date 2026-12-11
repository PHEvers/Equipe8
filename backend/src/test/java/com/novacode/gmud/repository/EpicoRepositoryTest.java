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

import com.novacode.gmud.model.Epico;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class EpicoRepositoryTest {

    @Autowired
    private EpicoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar Epico por ID")
    void devePersistirEConsultarEpico() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Epico epico = new Epico();
        epico.setProjeto(projeto);
        epico.setCodigo("EP-AUTH");
        epico.setNome("Autenticação e MFA");
        epico.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        Epico saved = repository.saveAndFlush(epico);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Epico::getCodigo, Epico::getNome)
                .containsExactly("EP-AUTH", "Autenticação e MFA");
    }

    @Test
    @DisplayName("Deve filtrar e paginar épicos por projeto")
    void deveFiltrarEPaginarEpicos() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);

        Epico e1 = new Epico();
        e1.setProjeto(projeto);
        e1.setCodigo("EP-2");
        e1.setNome("Segundo");
        e1.setCriadoEm(FIXED_NOW);
        repository.save(e1);

        Epico e2 = new Epico();
        e2.setProjeto(projeto);
        e2.setCodigo("EP-1");
        e2.setNome("Primeiro");
        e2.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(e2);

        // Stub

        // Act
        var page = repository.findAll(
                (root, q, cb) -> cb.equal(root.get("projeto").get("id"), projeto.getId()),
                PageRequest.of(0, 1, Sort.by("codigo").ascending()));

        // Assert
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(Epico::getCodigo).containsExactly("EP-1");
    }

    @Test
    @DisplayName("Deve impedir código duplicado de épico no mesmo projeto")
    void deveImpedirCodigoDuplicadoNoProjeto() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);

        Epico e1 = new Epico();
        e1.setProjeto(projeto);
        e1.setCodigo("EP-DUP");
        e1.setNome("Um");
        e1.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(e1);

        Epico e2 = new Epico();
        e2.setProjeto(projeto);
        e2.setCodigo("EP-DUP");
        e2.setNome("Dois");
        e2.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(e2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
