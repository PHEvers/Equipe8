package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.UnidadeNegocio;
import com.novacode.gmud.model.UserUnidadeNegocio;

@GmudDataJpaTest
class AppUserRepositoryTest {

    @Autowired
    private AppUserRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve buscar e verificar existência de usuário por username")
    void deveBuscarEVerificarExistenciaPorUsername() {
        // Arrange
        AppUser user = new AppUser();
        user.setUsername("joao.silva");
        user.setEmail("joao.silva@gmud.local");
        user.setPassword("hash-seguro");
        user.setFullName("João Silva");
        user.setCapacidadeSemanalHoras(new BigDecimal("40.00"));
        user.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(user);

        // Stub

        // Act & Assert
        assertThat(repository.findByUsername("joao.silva"))
                .get()
                .extracting(AppUser::getEmail, AppUser::getFullName)
                .containsExactly("joao.silva@gmud.local", "João Silva");
        assertThat(repository.existsByUsername("joao.silva")).isTrue();
        assertThat(repository.existsByUsername("inexistente")).isFalse();
    }

    @Test
    @DisplayName("Deve validar vínculo do usuário com unidade de negócio apenas quando unidade estiver ativa")
    void deveValidarVinculoComUnidadeAtiva() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);

        UnidadeNegocio ativa = new UnidadeNegocio();
        ativa.setCodigo("UN-AT");
        ativa.setNome("Unidade Ativa");
        ativa.setAtivo(true);
        ativa.setCriadoEm(FIXED_NOW);
        em.persistAndFlush(ativa);

        UnidadeNegocio inativa = new UnidadeNegocio();
        inativa.setCodigo("UN-IN");
        inativa.setNome("Unidade Inativa");
        inativa.setAtivo(false);
        inativa.setCriadoEm(FIXED_NOW);
        em.persistAndFlush(inativa);

        em.persistAndFlush(new UserUnidadeNegocio(user, ativa, true));
        em.persistAndFlush(new UserUnidadeNegocio(user, inativa, false));

        // Stub

        // Act & Assert
        assertThat(repository.existsByUsernameAndUnidadesNegocio_UnidadeNegocio_IdAndUnidadesNegocio_UnidadeNegocio_AtivoTrue(
                user.getUsername(), ativa.getId())).isTrue();
        assertThat(repository.existsByUsernameAndUnidadesNegocio_UnidadeNegocio_IdAndUnidadesNegocio_UnidadeNegocio_AtivoTrue(
                user.getUsername(), inativa.getId())).isFalse();
        assertThat(repository.existsByUsernameAndUnidadesNegocio_UnidadeNegocio_IdAndUnidadesNegocio_UnidadeNegocio_AtivoTrue(
                "outro", ativa.getId())).isFalse();
    }

    @Test
    @DisplayName("Deve impedir username duplicado em AppUser")
    void deveImpedirUsernameDuplicado() {
        // Arrange
        AppUser u1 = RepositoryTestFixtures.persistUser(em);
        AppUser u2 = new AppUser();
        u2.setUsername(u1.getUsername());
        u2.setEmail("outro@gmud.local");
        u2.setPassword("hash");
        u2.setFullName("Outro");
        u2.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(u2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
