package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.novacode.gmud.model.RolePermissao.RolePermissaoId;

class RolePermissaoTest {

    @Test
    @DisplayName("Deve montar chave composta no construtor tratando referências nulas")
    void deveMontarChaveCompostaTratandoNulos() {
        // Arrange
        Role role = new Role();
        role.setId(UUID.randomUUID());
        Permissao permissao = new Permissao();
        permissao.setId(UUID.randomUUID());

        // Stub

        // Act
        RolePermissao completo = new RolePermissao(role, permissao);
        RolePermissao nulo = new RolePermissao(null, null);

        // Assert
        assertThat(completo.getId()).isEqualTo(new RolePermissaoId(role.getId(), permissao.getId()));
        assertThat(completo.getRole()).isSameAs(role);
        assertThat(completo.getPermissao()).isSameAs(permissao);
        assertThat(nulo.getId()).isEqualTo(new RolePermissaoId(null, null));
    }

    @Test
    @DisplayName("Deve validar getters, setters, equals e hashCode de RolePermissaoId")
    void deveValidarEqualsEHashCodeDaChaveComposta() {
        // Arrange
        UUID roleId1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID roleId2 = UUID.fromString("22222222-2222-2222-2222-222222222222");
        UUID permId1 = UUID.fromString("33333333-3333-3333-3333-333333333333");
        UUID permId2 = UUID.fromString("44444444-4444-4444-4444-444444444444");

        RolePermissaoId idA = new RolePermissaoId();
        idA.setRoleId(roleId1);
        idA.setPermissaoId(permId1);
        RolePermissaoId idB = new RolePermissaoId(roleId1, permId1);
        RolePermissaoId diffRole = new RolePermissaoId(roleId2, permId1);
        RolePermissaoId diffPerm = new RolePermissaoId(roleId1, permId2);

        // Stub

        // Act & Assert
        assertThat(idA.getRoleId()).isEqualTo(roleId1);
        assertThat(idA.getPermissaoId()).isEqualTo(permId1);
        assertThat(idA).isEqualTo(idA);
        assertThat(idA).isEqualTo(idB);
        assertThat(idA.hashCode()).isEqualTo(idB.hashCode());
        assertThat(idA).isNotEqualTo(diffRole);
        assertThat(idA).isNotEqualTo(diffPerm);
        assertThat(idA).isNotEqualTo(null);
        assertThat(idA).isNotEqualTo(new Object());
    }
}
