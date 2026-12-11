package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.novacode.gmud.model.UserRole.UserRoleId;

class UserRoleTest {

    @Test
    @DisplayName("Deve montar chave composta em UserRole tratando referências nulas")
    void deveMontarChaveCompostaTratandoNulos() {
        // Arrange
        AppUser user = new AppUser();
        user.setId(UUID.randomUUID());
        Role role = new Role();
        role.setId(UUID.randomUUID());

        // Stub

        // Act
        UserRole completo = new UserRole(user, role);
        UserRole nulo = new UserRole(null, null);

        // Assert
        assertThat(completo.getId()).isEqualTo(new UserRoleId(user.getId(), role.getId()));
        assertThat(nulo.getId()).isEqualTo(new UserRoleId(null, null));
    }

    @Test
    @DisplayName("Deve diferenciar UserRoleId por userId e por roleId")
    void deveDiferenciarChavesCompostas() {
        // Arrange
        UUID u1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID u2 = UUID.fromString("22222222-2222-2222-2222-222222222222");
        UUID r1 = UUID.fromString("33333333-3333-3333-3333-333333333333");
        UUID r2 = UUID.fromString("44444444-4444-4444-4444-444444444444");

        UserRoleId base = new UserRoleId(u1, r1);
        UserRoleId mesmo = new UserRoleId(u1, r1);
        UserRoleId outroUser = new UserRoleId(u2, r1);
        UserRoleId outraRole = new UserRoleId(u1, r2);

        // Stub

        // Act & Assert
        assertThat(base).isEqualTo(base);
        assertThat(base).isEqualTo(mesmo);
        assertThat(base.hashCode()).isEqualTo(mesmo.hashCode());
        assertThat(base).isNotEqualTo(outroUser);
        assertThat(base).isNotEqualTo(outraRole);
        assertThat(base).isNotEqualTo(null);
        assertThat(base).isNotEqualTo("outro-tipo");
    }
}
