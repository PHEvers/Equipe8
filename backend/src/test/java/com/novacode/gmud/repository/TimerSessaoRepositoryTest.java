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
import com.novacode.gmud.model.TimerSessao;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class TimerSessaoRepositoryTest {

    @Autowired
    private TimerSessaoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar TimerSessao por ID")
    void devePersistirEConsultarTimerSessao() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);

        TimerSessao sessao = new TimerSessao();
        sessao.setUser(user);
        sessao.setTarefa(tarefa);
        sessao.setIniciadoEm(FIXED_NOW);
        sessao.setFinalizadoEm(FIXED_NOW.plusHours(1));
        sessao.setSegundosTrabalhados(3600);
        sessao.setStatus(TimerSessao.StatusTimer.STOPPED);
        sessao.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        TimerSessao saved = repository.saveAndFlush(sessao);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(TimerSessao::getStatus, TimerSessao::getSegundosTrabalhados)
                .containsExactly(TimerSessao.StatusTimer.STOPPED, 3600);
    }

    @Test
    @DisplayName("Deve filtrar sessões em execução via Specification")
    void deveFiltrarSessoesEmExecucao() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);

        TimerSessao running = new TimerSessao();
        running.setUser(user);
        running.setTarefa(tarefa);
        running.setIniciadoEm(FIXED_NOW);
        running.setStatus(TimerSessao.StatusTimer.RUNNING);
        running.setCriadoEm(FIXED_NOW);
        repository.save(running);

        TimerSessao stopped = new TimerSessao();
        stopped.setUser(user);
        stopped.setTarefa(tarefa);
        stopped.setIniciadoEm(FIXED_NOW);
        stopped.setFinalizadoEm(FIXED_NOW.plusMinutes(30));
        stopped.setStatus(TimerSessao.StatusTimer.STOPPED);
        stopped.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(stopped);

        // Stub

        // Act
        var ativas = repository.findAll((root, q, cb) -> cb.equal(root.get("status"), TimerSessao.StatusTimer.RUNNING));

        // Assert
        assertThat(ativas).extracting(TimerSessao::getId).containsExactly(running.getId());
    }

    @Test
    @DisplayName("Deve rejeitar TimerSessao sem tarefa obrigatória")
    void deveRejeitarSemTarefaObrigatoria() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        TimerSessao invalida = new TimerSessao();
        invalida.setUser(user);
        invalida.setIniciadoEm(FIXED_NOW);
        invalida.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalida))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
