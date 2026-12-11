package com.novacode.gmud.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.orm.jpa.JpaSystemException;

import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.UnidadeNegocio;
import com.novacode.gmud.model.UserUnidadeNegocio;
import com.novacode.gmud.model.UserUnidadeNegocio.UserUnidadeNegocioId;

@GmudDataJpaTest
class UserUnidadeNegocioRepositoryTest {

    @Autowired
    private UserUnidadeNegocioRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar UserUnidadeNegocio pela chave composta")
    void devePersistirEConsultarPorChaveComposta() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        UserUnidadeNegocio vinculo = new UserUnidadeNegocio(user, unidade, true);

        // Stub

        // Act
        UserUnidadeNegocio saved = repository.saveAndFlush(vinculo);
        UserUnidadeNegocioId id = new UserUnidadeNegocioId(user.getId(), unidade.getId());

        // Assert
        assertThat(saved.getId()).isEqualTo(id);
        assertThat(repository.findById(id))
                .get()
                .extracting(UserUnidadeNegocio::getGestorUnidade)
                .isEqualTo(true);
    }

    @Test
    @DisplayName("Deve filtrar gestores de unidade e excluir vínculo")
    void deveFiltrarGestoresEExcluirVinculo() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        UnidadeNegocio u1 = RepositoryTestFixtures.persistUnidade(em);
        UnidadeNegocio u2 = RepositoryTestFixtures.persistUnidade(em);
        UserUnidadeNegocio gestor = repository.save(new UserUnidadeNegocio(user, u1, true));
        repository.saveAndFlush(new UserUnidadeNegocio(user, u2, false));

        // Stub

        // Act
        var gestores = repository.findAll((root, q, cb) -> cb.and(
                cb.equal(root.get("id").get("userId"), user.getId()),
                cb.isTrue(root.get("gestorUnidade"))));
        repository.delete(gestor);
        repository.flush();

        // Assert
        assertThat(gestores).hasSize(1);
        assertThat(repository.existsById(gestor.getId())).isFalse();
    }

    @Test
    @DisplayName("Deve rejeitar UserUnidadeNegocio sem entidade associada")
    void deveRejeitarSemEntidadeAssociada() {
        // Arrange
        UserUnidadeNegocio invalido = new UserUnidadeNegocio();
        invalido.setId(new UserUnidadeNegocioId());

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalido))
                .isInstanceOf(JpaSystemException.class);
    }
}
