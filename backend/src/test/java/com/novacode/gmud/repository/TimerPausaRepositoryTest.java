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
import com.novacode.gmud.model.TimerPausa;
import com.novacode.gmud.model.TimerSessao;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class TimerPausaRepositoryTest {

    @Autowired
    private TimerPausaRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e buscar TimerPausa por ID")
    void devePersistirEBuscarTimerPausa() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        TimerSessao sessao = RepositoryTestFixtures.persistTimerSessao(em, user, tarefa);

        TimerPausa pausa = new TimerPausa();
        pausa.setTimerSessao(sessao);
        pausa.setInicio(FIXED_NOW);
        pausa.setFim(FIXED_NOW.plusMinutes(15));

        // Stub

        // Act
        TimerPausa saved = repository.saveAndFlush(pausa);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(TimerPausa::getInicio, TimerPausa::getFim)
                .containsExactly(FIXED_NOW, FIXED_NOW.plusMinutes(15));
    }

    @Test
    @DisplayName("Deve filtrar pausas em aberto via Specification")
    void deveFiltrarPausasEmAberto() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);
        TimerSessao sessao = RepositoryTestFixtures.persistTimerSessao(em, user, tarefa);

        TimerPausa aberta = new TimerPausa();
        aberta.setTimerSessao(sessao);
        aberta.setInicio(FIXED_NOW);
        repository.save(aberta);

        TimerPausa fechada = new TimerPausa();
        fechada.setTimerSessao(sessao);
        fechada.setInicio(FIXED_NOW.minusHours(1));
        fechada.setFim(FIXED_NOW.minusMinutes(30));
        repository.saveAndFlush(fechada);

        // Stub

        // Act
        var abertas = repository.findAll((root, q, cb) -> cb.isNull(root.get("fim")));

        // Assert
        assertThat(abertas).extracting(TimerPausa::getId).containsExactly(aberta.getId());
    }

    @Test
    @DisplayName("Deve rejeitar TimerPausa sem sessão de timer obrigatória")
    void deveRejeitarSemTimerSessao() {
        // Arrange
        TimerPausa invalida = new TimerPausa();
        invalida.setInicio(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalida))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
