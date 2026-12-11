package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.Integracao;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.RegistroExterno;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class RegistroExternoRepositoryTest {

    @Autowired
    private RegistroExternoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar RegistroExterno com payload JSON")
    void devePersistirEConsultarRegistroExterno() {
        // Arrange
        Integracao integracao = RepositoryTestFixtures.persistIntegracao(em);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);

        RegistroExterno registro = new RegistroExterno();
        registro.setIntegracao(integracao);
        registro.setTipoRegistro("ISSUE");
        registro.setIdentificadorExterno("JIRA-123");
        registro.setTarefa(tarefa);
        registro.setDadosOriginais("{\"key\":\"JIRA-123\",\"summary\":\"Bug\"}");
        registro.setSincronizadoEm(FIXED_NOW);

        // Stub

        // Act
        RegistroExterno saved = repository.saveAndFlush(registro);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(RegistroExterno::getIdentificadorExterno, RegistroExterno::getTipoRegistro)
                .containsExactly("JIRA-123", "ISSUE");
    }

    @Test
    @DisplayName("Deve filtrar registros externos por tipoRegistro via Specification")
    void deveFiltrarPorTipoRegistro() {
        // Arrange
        Integracao integracao = RepositoryTestFixtures.persistIntegracao(em);

        RegistroExterno r1 = new RegistroExterno();
        r1.setIntegracao(integracao);
        r1.setTipoRegistro("ISSUE");
        r1.setIdentificadorExterno("EXT-1");
        r1.setDadosOriginais("{\"id\":1}");
        r1.setSincronizadoEm(FIXED_NOW);
        repository.save(r1);

        RegistroExterno r2 = new RegistroExterno();
        r2.setIntegracao(integracao);
        r2.setTipoRegistro("PR");
        r2.setIdentificadorExterno("EXT-2");
        r2.setDadosOriginais("{\"id\":2}");
        r2.setSincronizadoEm(FIXED_NOW);
        repository.saveAndFlush(r2);

        // Stub

        // Act
        var prs = repository.findAll((root, q, cb) -> cb.equal(root.get("tipoRegistro"), "PR"));

        // Assert
        assertThat(prs).extracting(RegistroExterno::getIdentificadorExterno).containsExactly("EXT-2");
    }

    @Test
    @DisplayName("Deve impedir chave externa duplicada na mesma integração")
    void deveImpedirRegistroDuplicadoNaIntegracao() {
        // Arrange
        Integracao integracao = RepositoryTestFixtures.persistIntegracao(em);

        RegistroExterno r1 = new RegistroExterno();
        r1.setIntegracao(integracao);
        r1.setTipoRegistro("ISSUE");
        r1.setIdentificadorExterno("DUP-1");
        r1.setDadosOriginais("{}");
        r1.setSincronizadoEm(FIXED_NOW);
        repository.saveAndFlush(r1);

        RegistroExterno r2 = new RegistroExterno();
        r2.setIntegracao(integracao);
        r2.setTipoRegistro("ISSUE");
        r2.setIdentificadorExterno("DUP-1");
        r2.setDadosOriginais("{}");
        r2.setSincronizadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(r2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
