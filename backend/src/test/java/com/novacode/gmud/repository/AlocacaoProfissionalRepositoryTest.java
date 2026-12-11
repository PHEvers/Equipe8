package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.AlocacaoProfissional;
import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.Cliente;
import com.novacode.gmud.model.Contrato;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class AlocacaoProfissionalRepositoryTest {

    @Autowired
    private AlocacaoProfissionalRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e buscar AlocacaoProfissional por ID")
    void devePersistirEBuscarAlocacao() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        Cliente cliente = RepositoryTestFixtures.persistCliente(em);
        Contrato contrato = RepositoryTestFixtures.persistContrato(em, cliente);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);

        AlocacaoProfissional alocacao = new AlocacaoProfissional();
        alocacao.setUser(user);
        alocacao.setContrato(contrato);
        alocacao.setProjeto(projeto);
        alocacao.setDataInicio(LocalDate.of(2026, 6, 1));
        alocacao.setPercentualAlocacao(new BigDecimal("50.00"));
        alocacao.setHorasSemanais(new BigDecimal("20.00"));
        alocacao.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        AlocacaoProfissional saved = repository.saveAndFlush(alocacao);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(AlocacaoProfissional::getPercentualAlocacao, AlocacaoProfissional::getHorasSemanais)
                .containsExactly(new BigDecimal("50.00"), new BigDecimal("20.00"));
    }

    @Test
    @DisplayName("Deve filtrar alocações faturáveis e excluir registro")
    void deveFiltrarEExcluirAlocacao() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        Cliente cliente = RepositoryTestFixtures.persistCliente(em);
        Contrato contrato = RepositoryTestFixtures.persistContrato(em, cliente);

        AlocacaoProfissional fat = new AlocacaoProfissional();
        fat.setUser(user);
        fat.setContrato(contrato);
        fat.setDataInicio(LocalDate.of(2026, 6, 1));
        fat.setFaturavel(true);
        fat.setCriadoEm(FIXED_NOW);
        repository.save(fat);

        AlocacaoProfissional naoFat = new AlocacaoProfissional();
        naoFat.setUser(user);
        naoFat.setContrato(contrato);
        naoFat.setDataInicio(LocalDate.of(2026, 7, 1));
        naoFat.setFaturavel(false);
        naoFat.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(naoFat);

        // Stub

        // Act
        var faturaveis = repository.findAll((root, q, cb) -> cb.isTrue(root.get("faturavel")));
        repository.delete(naoFat);
        repository.flush();

        // Assert
        assertThat(faturaveis).extracting(AlocacaoProfissional::getId).containsExactly(fat.getId());
        assertThat(repository.existsById(naoFat.getId())).isFalse();
    }

    @Test
    @DisplayName("Deve rejeitar AlocacaoProfissional sem contrato obrigatório")
    void deveRejeitarSemContratoObrigatorio() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        AlocacaoProfissional invalida = new AlocacaoProfissional();
        invalida.setUser(user);
        invalida.setDataInicio(LocalDate.of(2026, 6, 1));
        invalida.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalida))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
