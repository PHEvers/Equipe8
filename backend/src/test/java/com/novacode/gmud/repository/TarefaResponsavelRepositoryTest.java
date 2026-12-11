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
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.model.TarefaResponsavel;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class TarefaResponsavelRepositoryTest {

    @Autowired
    private TarefaResponsavelRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar TarefaResponsavel por ID")
    void devePersistirEConsultarTarefaResponsavel() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        AppUser user = RepositoryTestFixtures.persistUser(em);

        TarefaResponsavel responsavel = new TarefaResponsavel();
        responsavel.setTarefa(tarefa);
        responsavel.setUser(user);
        responsavel.setPapelTarefa(TarefaResponsavel.PapelTarefa.RESPONSAVEL);
        responsavel.setResponsavelPrincipal(true);
        responsavel.setAtribuidoEm(FIXED_NOW);

        // Stub

        // Act
        TarefaResponsavel saved = repository.saveAndFlush(responsavel);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(TarefaResponsavel::getResponsavelPrincipal, TarefaResponsavel::getPapelTarefa)
                .containsExactly(true, TarefaResponsavel.PapelTarefa.RESPONSAVEL);
    }

    @Test
    @DisplayName("Deve filtrar responsáveis principais via Specification")
    void deveFiltrarResponsaveisPrincipais() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        AppUser u1 = RepositoryTestFixtures.persistUser(em);
        AppUser u2 = RepositoryTestFixtures.persistUser(em);

        TarefaResponsavel principal = new TarefaResponsavel();
        principal.setTarefa(tarefa);
        principal.setUser(u1);
        principal.setResponsavelPrincipal(true);
        principal.setAtribuidoEm(FIXED_NOW);
        repository.save(principal);

        TarefaResponsavel revisor = new TarefaResponsavel();
        revisor.setTarefa(tarefa);
        revisor.setUser(u2);
        revisor.setPapelTarefa(TarefaResponsavel.PapelTarefa.REVISOR);
        revisor.setResponsavelPrincipal(false);
        revisor.setAtribuidoEm(FIXED_NOW);
        repository.saveAndFlush(revisor);

        // Stub

        // Act
        var encontrados = repository.findAll((root, q, cb) -> cb.isTrue(root.get("responsavelPrincipal")));

        // Assert
        assertThat(encontrados).extracting(TarefaResponsavel::getId).containsExactly(principal.getId());
    }

    @Test
    @DisplayName("Deve rejeitar TarefaResponsavel sem usuário obrigatório")
    void deveRejeitarSemUsuarioObrigatorio() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);

        TarefaResponsavel invalido = new TarefaResponsavel();
        invalido.setTarefa(tarefa);
        invalido.setAtribuidoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalido))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
