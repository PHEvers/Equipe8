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
import com.novacode.gmud.model.Sincronizacao;

@GmudDataJpaTest
class SincronizacaoRepositoryTest {

    @Autowired
    private SincronizacaoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar Sincronizacao por ID")
    void devePersistirEConsultarSincronizacao() {
        // Arrange
        Integracao integracao = RepositoryTestFixtures.persistIntegracao(em);
        Sincronizacao sync = new Sincronizacao();
        sync.setIntegracao(integracao);
        sync.setStatus(Sincronizacao.StatusSincronizacao.CONCLUIDA);
        sync.setRegistrosConsultados(15);
        sync.setRegistrosImportados(10);
        sync.setRegistrosAtualizados(5);
        sync.setInicio(FIXED_NOW);
        sync.setFim(FIXED_NOW.plusMinutes(2));
        sync.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        Sincronizacao saved = repository.saveAndFlush(sync);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Sincronizacao::getStatus, Sincronizacao::getRegistrosImportados)
                .containsExactly(Sincronizacao.StatusSincronizacao.CONCLUIDA, 10);
    }

    @Test
    @DisplayName("Deve filtrar sincronizações com erro via Specification")
    void deveFiltrarSincronizacoesComErro() {
        // Arrange
        Integracao integracao = RepositoryTestFixtures.persistIntegracao(em);

        Sincronizacao ok = new Sincronizacao();
        ok.setIntegracao(integracao);
        ok.setStatus(Sincronizacao.StatusSincronizacao.CONCLUIDA);
        ok.setRegistrosComErro(0);
        ok.setCriadoEm(FIXED_NOW);
        repository.save(ok);

        Sincronizacao erro = new Sincronizacao();
        erro.setIntegracao(integracao);
        erro.setStatus(Sincronizacao.StatusSincronizacao.ERRO);
        erro.setRegistrosComErro(3);
        erro.setDetalhesErro("Timeout externo");
        erro.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(erro);

        // Stub

        // Act
        var comErro = repository.findAll((root, q, cb) -> cb.greaterThan(root.get("registrosComErro"), 0));

        // Assert
        assertThat(comErro).extracting(Sincronizacao::getDetalhesErro).containsExactly("Timeout externo");
    }

    @Test
    @DisplayName("Deve rejeitar Sincronizacao sem integração obrigatória")
    void deveRejeitarSemIntegracaoObrigatoria() {
        // Arrange
        Sincronizacao invalida = new Sincronizacao();
        invalida.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalida))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
