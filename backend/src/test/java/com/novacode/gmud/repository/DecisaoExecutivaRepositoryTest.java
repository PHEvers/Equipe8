package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.DecisaoExecutiva;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class DecisaoExecutivaRepositoryTest {

    @Autowired
    private DecisaoExecutivaRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e buscar DecisaoExecutiva por ID")
    void devePersistirEBuscarDecisaoExecutiva() {
        // Arrange
        AppUser decisor = RepositoryTestFixtures.persistUser(em);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);

        DecisaoExecutiva decisao = new DecisaoExecutiva();
        decisao.setUnidadeNegocio(unidade);
        decisao.setProjeto(projeto);
        decisao.setDecididoPor(decisor);
        decisao.setTipoDecisao("UNIFICAR_ESCOPO");
        decisao.setTitulo("Consolidar módulo de relatórios");
        decisao.setUnidadesNotificadas(true);
        decisao.setDecididoEm(FIXED_NOW);

        // Stub

        // Act
        DecisaoExecutiva saved = repository.saveAndFlush(decisao);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(DecisaoExecutiva::getTipoDecisao, DecisaoExecutiva::getUnidadesNotificadas)
                .containsExactly("UNIFICAR_ESCOPO", true);
    }

    @Test
    @DisplayName("Deve filtrar decisões notificadas e remover registro")
    void deveFiltrarERemoverDecisao() {
        // Arrange
        AppUser decisor = RepositoryTestFixtures.persistUser(em);
        DecisaoExecutiva notificada = new DecisaoExecutiva();
        notificada.setDecididoPor(decisor);
        notificada.setTipoDecisao("APROVAR");
        notificada.setTitulo("Notificada");
        notificada.setUnidadesNotificadas(true);
        notificada.setDecididoEm(FIXED_NOW);
        repository.save(notificada);

        DecisaoExecutiva pendente = new DecisaoExecutiva();
        pendente.setDecididoPor(decisor);
        pendente.setTipoDecisao("ADIAR");
        pendente.setTitulo("Pendente");
        pendente.setUnidadesNotificadas(false);
        pendente.setDecididoEm(FIXED_NOW);
        repository.saveAndFlush(pendente);

        // Stub

        // Act
        var notificadas = repository.findAll((root, q, cb) -> cb.isTrue(root.get("unidadesNotificadas")));
        repository.delete(pendente);
        repository.flush();

        // Assert
        assertThat(notificadas).extracting(DecisaoExecutiva::getTitulo).containsExactly("Notificada");
        assertThat(repository.existsById(pendente.getId())).isFalse();
    }

    @Test
    @DisplayName("Deve rejeitar DecisaoExecutiva sem decisor obrigatório")
    void deveRejeitarSemDecisorObrigatorio() {
        // Arrange
        DecisaoExecutiva invalida = new DecisaoExecutiva();
        invalida.setTipoDecisao("APROVAR");
        invalida.setTitulo("Sem decisor");
        invalida.setDecididoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalida))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
