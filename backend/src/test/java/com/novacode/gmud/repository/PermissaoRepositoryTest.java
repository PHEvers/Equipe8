package com.novacode.gmud.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.novacode.gmud.model.Permissao;

@GmudDataJpaTest
class PermissaoRepositoryTest {

    @Autowired
    private PermissaoRepository repository;

    @Test
    @DisplayName("Deve persistir e consultar Permissao por ID")
    void devePersistirEConsultarPermissao() {
        // Arrange
        Permissao permissao = new Permissao();
        permissao.setCodigo("PROJETO_CRIAR");
        permissao.setDescricao("Permite criar projetos");
        permissao.setEnabled(true);

        // Stub

        // Act
        Permissao saved = repository.saveAndFlush(permissao);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Permissao::getCodigo, Permissao::getEnabled)
                .containsExactly("PROJETO_CRIAR", true);
    }

    @Test
    @DisplayName("Deve paginar e filtrar Permissao via Specification")
    void devePaginarEFiltrarPermissao() {
        // Arrange
        Permissao p1 = new Permissao();
        p1.setCodigo("Z_EXCLUIR");
        p1.setEnabled(true);
        repository.save(p1);

        Permissao p2 = new Permissao();
        p2.setCodigo("A_LISTAR");
        p2.setEnabled(true);
        repository.save(p2);

        Permissao p3 = new Permissao();
        p3.setCodigo("B_INATIVA");
        p3.setEnabled(false);
        repository.saveAndFlush(p3);

        // Stub

        // Act
        var page = repository.findAll(
                (root, q, cb) -> cb.isTrue(root.get("enabled")),
                PageRequest.of(0, 1, Sort.by("codigo").ascending()));

        // Assert
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(Permissao::getCodigo).containsExactly("A_LISTAR");
    }

    @Test
    @DisplayName("Deve impedir código duplicado em Permissao")
    void deveImpedirCodigoDuplicado() {
        // Arrange
        Permissao p1 = new Permissao();
        p1.setCodigo("PERM_UNICA");
        repository.saveAndFlush(p1);

        Permissao p2 = new Permissao();
        p2.setCodigo("PERM_UNICA");

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(p2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
