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

import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.Cliente;

@GmudDataJpaTest
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar Cliente com responsável de conta")
    void devePersistirEConsultarCliente() {
        // Arrange
        AppUser responsavel = RepositoryTestFixtures.persistUser(em);
        Cliente cliente = new Cliente();
        cliente.setCodigo("CLI-ACME");
        cliente.setNome("ACME S.A.");
        cliente.setSegmento("Tecnologia");
        cliente.setResponsavelConta(responsavel);
        cliente.setAtivo(true);
        cliente.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        Cliente saved = repository.saveAndFlush(cliente);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Cliente::getCodigo, Cliente::getNome)
                .containsExactly("CLI-ACME", "ACME S.A.");
    }

    @Test
    @DisplayName("Deve filtrar clientes ativos e paginar com ordenação")
    void deveFiltrarEPaginarClientes() {
        // Arrange
        Cliente c1 = new Cliente();
        c1.setCodigo("CLI-B");
        c1.setNome("Cliente B");
        c1.setAtivo(true);
        c1.setCriadoEm(FIXED_NOW);
        repository.save(c1);

        Cliente c2 = new Cliente();
        c2.setCodigo("CLI-A");
        c2.setNome("Cliente A");
        c2.setAtivo(true);
        c2.setCriadoEm(FIXED_NOW);
        repository.save(c2);

        Cliente c3 = new Cliente();
        c3.setCodigo("CLI-C");
        c3.setNome("Cliente C");
        c3.setAtivo(false);
        c3.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(c3);

        // Stub

        // Act
        var page = repository.findAll(
                (root, q, cb) -> cb.isTrue(root.get("ativo")),
                PageRequest.of(0, 1, Sort.by("codigo").ascending()));

        // Assert
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(Cliente::getCodigo).containsExactly("CLI-A");
    }

    @Test
    @DisplayName("Deve impedir código duplicado em Cliente")
    void deveImpedirCodigoDuplicado() {
        // Arrange
        Cliente c1 = new Cliente();
        c1.setCodigo("CLI-DUP");
        c1.setNome("Primeiro");
        c1.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(c1);

        Cliente c2 = new Cliente();
        c2.setCodigo("CLI-DUP");
        c2.setNome("Segundo");
        c2.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(c2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
