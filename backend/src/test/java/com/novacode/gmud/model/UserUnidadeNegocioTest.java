package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.novacode.gmud.model.UserUnidadeNegocio.UserUnidadeNegocioId;

class UserUnidadeNegocioTest {

    @Test
    @DisplayName("Deve aplicar padrão false para gestorUnidade e tratar referências nulas")
    void deveAplicarPadraoETratarNulosNoConstrutor() {
        // Arrange
        AppUser user = new AppUser();
        user.setId(UUID.randomUUID());
        UnidadeNegocio unidade = new UnidadeNegocio();
        unidade.setId(UUID.randomUUID());

        // Stub

        // Act
        UserUnidadeNegocio completo = new UserUnidadeNegocio(user, unidade, true);
        UserUnidadeNegocio nulo = new UserUnidadeNegocio(null, null, null);

        // Assert
        assertThat(completo.getGestorUnidade()).isTrue();
        assertThat(completo.getId()).isEqualTo(new UserUnidadeNegocioId(user.getId(), unidade.getId()));
        assertThat(nulo.getGestorUnidade()).isFalse();
        assertThat(nulo.getId()).isEqualTo(new UserUnidadeNegocioId(null, null));
    }

    @Test
    @DisplayName("Deve diferenciar UserUnidadeNegocioId por userId e unidadeNegocioId")
    void deveDiferenciarChaveComposta() {
        // Arrange
        UUID u1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID u2 = UUID.fromString("22222222-2222-2222-2222-222222222222");
        UUID un1 = UUID.fromString("33333333-3333-3333-3333-333333333333");
        UUID un2 = UUID.fromString("44444444-4444-4444-4444-444444444444");

        UserUnidadeNegocioId base = new UserUnidadeNegocioId(u1, un1);

        // Stub

        // Act & Assert
        assertThat(base).isEqualTo(base);
        assertThat(base).isEqualTo(new UserUnidadeNegocioId(u1, un1));
        assertThat(base).isNotEqualTo(new UserUnidadeNegocioId(u2, un1));
        assertThat(base).isNotEqualTo(new UserUnidadeNegocioId(u1, un2));
        assertThat(base).isNotEqualTo(null);
        assertThat(base).isNotEqualTo(new Object());
    }
}
