package com.novacode.gmud.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.orm.jpa.JpaSystemException;

import com.novacode.gmud.model.Permissao;
import com.novacode.gmud.model.Role;
import com.novacode.gmud.model.RolePermissao;
import com.novacode.gmud.model.RolePermissao.RolePermissaoId;

@GmudDataJpaTest
class RolePermissaoRepositoryTest {

    @Autowired
    private RolePermissaoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar RolePermissao pela chave composta")
    void devePersistirEConsultarPorChaveComposta() {
        // Arrange
        Role role = RepositoryTestFixtures.persistRole(em);
        Permissao permissao = RepositoryTestFixtures.persistPermissao(em);
        RolePermissao vinculo = new RolePermissao(role, permissao);

        // Stub

        // Act
        RolePermissao saved = repository.saveAndFlush(vinculo);
        RolePermissaoId id = new RolePermissaoId(role.getId(), permissao.getId());

        // Assert
        assertThat(saved.getId()).isEqualTo(id);
        assertThat(repository.findById(id)).isPresent();
    }

    @Test
    @DisplayName("Deve filtrar RolePermissao por papel e excluir vínculo")
    void deveFiltrarEExcluirVinculo() {
        // Arrange
        Role role = RepositoryTestFixtures.persistRole(em);
        Permissao p1 = RepositoryTestFixtures.persistPermissao(em);
        Permissao p2 = RepositoryTestFixtures.persistPermissao(em);
        repository.save(new RolePermissao(role, p1));
        RolePermissao segundo = repository.saveAndFlush(new RolePermissao(role, p2));

        // Stub

        // Act
        var lista = repository.findAll((root, q, cb) -> cb.equal(root.get("id").get("roleId"), role.getId()));
        repository.deleteById(segundo.getId());
        repository.flush();

        // Assert
        assertThat(lista).hasSize(2);
        assertThat(repository.findById(segundo.getId())).isEmpty();
    }

    @Test
    @DisplayName("Deve rejeitar RolePermissao sem relacionamentos obrigatórios")
    void deveRejeitarSemRelacionamentosObrigatorios() {
        // Arrange
        RolePermissao invalido = new RolePermissao();
        invalido.setId(new RolePermissaoId());

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalido))
                .isInstanceOf(JpaSystemException.class);
    }
}
