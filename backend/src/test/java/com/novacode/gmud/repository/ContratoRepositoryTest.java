package com.novacode.gmud.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.novacode.gmud.model.Cliente;
import com.novacode.gmud.model.Contrato;

@GmudDataJpaTest
class ContratoRepositoryTest {

    @Autowired
    private ContratoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir Contrato preenchendo criadoEm via PrePersist")
    void devePersistirContratoComPrePersist() {
        // Arrange
        Cliente cliente = RepositoryTestFixtures.persistCliente(em);
        Contrato contrato = new Contrato();
        contrato.setCliente(cliente);
        contrato.setCodigo("CTR-2026-01");
        contrato.setNome("Sustentação ERP");
        contrato.setModeloCobranca(Contrato.ModeloCobranca.TIME_MATERIAL);
        contrato.setDataInicio(LocalDate.of(2026, 1, 1));
        contrato.setHorasContratadas(new BigDecimal("1000.00"));

        // Stub

        // Act
        Contrato saved = repository.saveAndFlush(contrato);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCriadoEm()).isNotNull();
        assertThat(saved.getMoeda()).isEqualTo("BRL");
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Contrato::getCodigo, Contrato::getModeloCobranca)
                .containsExactly("CTR-2026-01", Contrato.ModeloCobranca.TIME_MATERIAL);
    }

    @Test
    @DisplayName("Deve filtrar contratos por modelo de cobrança e paginar")
    void deveFiltrarPorModeloCobranca() {
        // Arrange
        Cliente cliente = RepositoryTestFixtures.persistCliente(em);
        Contrato c1 = new Contrato();
        c1.setCliente(cliente);
        c1.setCodigo("CTR-TM");
        c1.setNome("Time Material");
        c1.setModeloCobranca(Contrato.ModeloCobranca.TIME_MATERIAL);
        c1.setDataInicio(LocalDate.of(2026, 1, 1));
        repository.save(c1);

        Contrato c2 = new Contrato();
        c2.setCliente(cliente);
        c2.setCodigo("CTR-FP");
        c2.setNome("Fixed Price");
        c2.setModeloCobranca(Contrato.ModeloCobranca.FIXED_PRICE);
        c2.setDataInicio(LocalDate.of(2026, 2, 1));
        repository.saveAndFlush(c2);

        // Stub

        // Act
        var page = repository.findAll(
                (root, q, cb) -> cb.equal(root.get("modeloCobranca"), Contrato.ModeloCobranca.FIXED_PRICE),
                PageRequest.of(0, 10, Sort.by("codigo").ascending()));

        // Assert
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent()).extracting(Contrato::getCodigo).containsExactly("CTR-FP");
    }

    @Test
    @DisplayName("Deve impedir código duplicado em Contrato")
    void deveImpedirCodigoDuplicado() {
        // Arrange
        Cliente cliente = RepositoryTestFixtures.persistCliente(em);
        Contrato c1 = new Contrato();
        c1.setCliente(cliente);
        c1.setCodigo("CTR-DUP");
        c1.setNome("Primeiro");
        c1.setModeloCobranca(Contrato.ModeloCobranca.DEDICATED_TEAM);
        c1.setDataInicio(LocalDate.of(2026, 1, 1));
        repository.saveAndFlush(c1);

        Contrato c2 = new Contrato();
        c2.setCliente(cliente);
        c2.setCodigo("CTR-DUP");
        c2.setNome("Segundo");
        c2.setModeloCobranca(Contrato.ModeloCobranca.DEDICATED_TEAM);
        c2.setDataInicio(LocalDate.of(2026, 1, 1));

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(c2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
