package com.novacode.gmud.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.orm.jpa.JpaSystemException;

import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.Role;
import com.novacode.gmud.model.UserRole;
import com.novacode.gmud.model.UserRole.UserRoleId;

@GmudDataJpaTest
class UserRoleRepositoryTest {

    @Autowired
    private UserRoleRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar UserRole pela chave composta")
    void devePersistirEConsultarPorChaveComposta() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        Role role = RepositoryTestFixtures.persistRole(em);
        UserRole vinculo = new UserRole(user, role);

        // Stub

        // Act
        UserRole saved = repository.saveAndFlush(vinculo);
        UserRoleId id = new UserRoleId(user.getId(), role.getId());

        // Assert
        assertThat(saved.getId()).isEqualTo(id);
        assertThat(repository.findById(id)).isPresent();
    }

    @Test
    @DisplayName("Deve filtrar UserRole por Specification e remover vínculo existente")
    void deveFiltrarERemoverVinculo() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        Role r1 = RepositoryTestFixtures.persistRole(em);
        Role r2 = RepositoryTestFixtures.persistRole(em);
        repository.save(new UserRole(user, r1));
        UserRole segundo = repository.saveAndFlush(new UserRole(user, r2));

        // Stub

        // Act
        var encontrados = repository.findAll((root, q, cb) -> cb.equal(root.get("id").get("userId"), user.getId()));
        repository.delete(segundo);
        repository.flush();

        // Assert
        assertThat(encontrados).hasSize(2);
        assertThat(repository.existsById(segundo.getId())).isFalse();
    }

    @Test
    @DisplayName("Deve rejeitar UserRole sem usuário associado")
    void deveRejeitarUserRoleSemUsuario() {
        // Arrange
        UserRole invalido = new UserRole();
        invalido.setId(new UserRoleId());

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalido))
                .isInstanceOf(JpaSystemException.class);
    }
}
