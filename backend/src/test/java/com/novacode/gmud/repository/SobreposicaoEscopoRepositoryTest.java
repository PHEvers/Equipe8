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

import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.SobreposicaoEscopo;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class SobreposicaoEscopoRepositoryTest {

    @Autowired
    private SobreposicaoEscopoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e buscar SobreposicaoEscopo por ID")
    void devePersistirEBuscarSobreposicao() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto origem = RepositoryTestFixtures.persistProjeto(em, unidade);
        Projeto destino = RepositoryTestFixtures.persistProjeto(em, unidade);

        SobreposicaoEscopo sobreposicao = new SobreposicaoEscopo();
        sobreposicao.setProjetoOrigem(origem);
        sobreposicao.setProjetoDestino(destino);
        sobreposicao.setSimilaridadePct(new BigDecimal("82.50"));
        sobreposicao.setEntregaveisCompartilhados(3);
        sobreposicao.setAnaliseIa("Escopos sobrepostos em autenticação");
        sobreposicao.setStatus(SobreposicaoEscopo.StatusSobreposicao.DETECTADA);
        sobreposicao.setDetectadoEm(FIXED_NOW);

        // Stub

        // Act
        SobreposicaoEscopo saved = repository.saveAndFlush(sobreposicao);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(SobreposicaoEscopo::getSimilaridadePct, SobreposicaoEscopo::getEntregaveisCompartilhados)
                .containsExactly(new BigDecimal("82.50"), 3);
    }

    @Test
    @DisplayName("Deve filtrar sobreposições por status via Specification")
    void deveFiltrarPorStatus() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto p1 = RepositoryTestFixtures.persistProjeto(em, unidade);
        Projeto p2 = RepositoryTestFixtures.persistProjeto(em, unidade);
        Projeto p3 = RepositoryTestFixtures.persistProjeto(em, unidade);

        SobreposicaoEscopo detectada = new SobreposicaoEscopo();
        detectada.setProjetoOrigem(p1);
        detectada.setProjetoDestino(p2);
        detectada.setSimilaridadePct(new BigDecimal("70.00"));
        detectada.setAnaliseIa("Detectada");
        detectada.setStatus(SobreposicaoEscopo.StatusSobreposicao.DETECTADA);
        detectada.setDetectadoEm(FIXED_NOW);
        repository.save(detectada);

        SobreposicaoEscopo consolidada = new SobreposicaoEscopo();
        consolidada.setProjetoOrigem(p1);
        consolidada.setProjetoDestino(p3);
        consolidada.setSimilaridadePct(new BigDecimal("40.00"));
        consolidada.setAnaliseIa("Consolidada");
        consolidada.setStatus(SobreposicaoEscopo.StatusSobreposicao.CONSOLIDADA);
        consolidada.setDetectadoEm(FIXED_NOW);
        repository.saveAndFlush(consolidada);

        // Stub

        // Act
        var encontradas = repository.findAll((root, q, cb) ->
                cb.equal(root.get("status"), SobreposicaoEscopo.StatusSobreposicao.CONSOLIDADA));

        // Assert
        assertThat(encontradas).extracting(SobreposicaoEscopo::getAnaliseIa).containsExactly("Consolidada");
    }

    @Test
    @DisplayName("Deve rejeitar SobreposicaoEscopo sem análise obrigatória")
    void deveRejeitarSemAnaliseObrigatoria() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto origem = RepositoryTestFixtures.persistProjeto(em, unidade);
        Projeto destino = RepositoryTestFixtures.persistProjeto(em, unidade);

        SobreposicaoEscopo invalida = new SobreposicaoEscopo();
        invalida.setProjetoOrigem(origem);
        invalida.setProjetoDestino(destino);
        invalida.setSimilaridadePct(new BigDecimal("50.00"));
        invalida.setDetectadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalida))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
