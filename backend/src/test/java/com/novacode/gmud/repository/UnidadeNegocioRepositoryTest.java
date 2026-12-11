package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class UnidadeNegocioRepositoryTest {

    @Autowired
    private UnidadeNegocioRepository repository;

    @Test
    @DisplayName("Deve persistir e buscar UnidadeNegocio por ID")
    void devePersistirEBuscarUnidadeNegocio() {
        // Arrange
        UnidadeNegocio unidade = new UnidadeNegocio();
        unidade.setCodigo("UN-CORE");
        unidade.setNome("Unidade Core");
        unidade.setCidadeUf("São Paulo/SP");
        unidade.setAtivo(true);
        unidade.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        UnidadeNegocio saved = repository.saveAndFlush(unidade);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(UnidadeNegocio::getCodigo, UnidadeNegocio::getNome)
                .containsExactly("UN-CORE", "Unidade Core");
    }

    @Test
    @DisplayName("Deve filtrar unidades ativas por Specification com paginação e ordenação")
    void deveFiltrarEPaginarUnidades() {
        // Arrange
        UnidadeNegocio u1 = new UnidadeNegocio();
        u1.setCodigo("UN-B");
        u1.setNome("Unidade B");
        u1.setAtivo(true);
        u1.setCriadoEm(FIXED_NOW);
        repository.save(u1);

        UnidadeNegocio u2 = new UnidadeNegocio();
        u2.setCodigo("UN-A");
        u2.setNome("Unidade A");
        u2.setAtivo(true);
        u2.setCriadoEm(FIXED_NOW);
        repository.save(u2);

        UnidadeNegocio u3 = new UnidadeNegocio();
        u3.setCodigo("UN-C");
        u3.setNome("Unidade C");
        u3.setAtivo(false);
        u3.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(u3);

        Specification<UnidadeNegocio> apenasAtivas = (root, q, cb) -> cb.isTrue(root.get("ativo"));

        // Stub

        // Act
        var page = repository.findAll(apenasAtivas, PageRequest.of(0, 1, Sort.by("codigo").ascending()));

        // Assert
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(UnidadeNegocio::getCodigo).containsExactly("UN-A");
    }

    @Test
    @DisplayName("Deve impedir código duplicado em UnidadeNegocio")
    void deveImpedirCodigoDuplicado() {
        // Arrange
        UnidadeNegocio u1 = new UnidadeNegocio();
        u1.setCodigo("UN-DUP");
        u1.setNome("Unidade Um");
        u1.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(u1);

        UnidadeNegocio u2 = new UnidadeNegocio();
        u2.setCodigo("UN-DUP");
        u2.setNome("Unidade Dois");
        u2.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(u2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
