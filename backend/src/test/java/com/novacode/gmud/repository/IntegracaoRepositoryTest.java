package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.Equipe;
import com.novacode.gmud.model.Integracao;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class IntegracaoRepositoryTest {

    @Autowired
    private IntegracaoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar Integracao vinculada à unidade e equipe")
    void devePersistirEConsultarIntegracao() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Equipe equipe = RepositoryTestFixtures.persistEquipe(em, unidade);

        Integracao integracao = new Integracao();
        integracao.setUnidadeNegocio(unidade);
        integracao.setEquipe(equipe);
        integracao.setNome("Jira Corporativo");
        integracao.setTipo("ISSUE_TRACKER");
        integracao.setSistema("JIRA");
        integracao.setAtivo(true);
        integracao.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        Integracao saved = repository.saveAndFlush(integracao);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Integracao::getNome, Integracao::getSistema)
                .containsExactly("Jira Corporativo", "JIRA");
    }

    @Test
    @DisplayName("Deve filtrar integrações por sistema via Specification")
    void deveFiltrarPorSistema() {
        // Arrange
        Integracao jira = new Integracao();
        jira.setNome("Jira");
        jira.setTipo("ISSUE_TRACKER");
        jira.setSistema("JIRA");
        jira.setCriadoEm(FIXED_NOW);
        repository.save(jira);

        Integracao github = new Integracao();
        github.setNome("GitHub");
        github.setTipo("SCM");
        github.setSistema("GITHUB");
        github.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(github);

        // Stub

        // Act
        var encontradas = repository.findAll((root, q, cb) -> cb.equal(root.get("sistema"), "GITHUB"));

        // Assert
        assertThat(encontradas).extracting(Integracao::getNome).containsExactly("GitHub");
    }

    @Test
    @DisplayName("Deve rejeitar Integracao sem nome obrigatório")
    void deveRejeitarSemNomeObrigatorio() {
        // Arrange
        Integracao invalida = new Integracao();
        invalida.setTipo("SCM");
        invalida.setSistema("GITLAB");
        invalida.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalida))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
