package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.novacode.gmud.model.Epico;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.Sprint;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class TarefaRepositoryTest {

    @Autowired
    private TarefaRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar Tarefa associada a Projeto, Epico e Sprint")
    void devePersistirEConsultarTarefa() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Epico epico = RepositoryTestFixtures.persistEpico(em, projeto);
        Sprint sprint = RepositoryTestFixtures.persistSprint(em, unidade);

        Tarefa tarefa = new Tarefa();
        tarefa.setProjeto(projeto);
        tarefa.setEpico(epico);
        tarefa.setSprint(sprint);
        tarefa.setCodigo("GM-101");
        tarefa.setTitulo("Implementar testes de repositório");
        tarefa.setStatus(Tarefa.StatusTarefa.EM_ANDAMENTO);
        tarefa.setTipo(Tarefa.TipoTarefa.STORY);
        tarefa.setPrioridade(Tarefa.PrioridadeTarefa.ALTA);
        tarefa.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        Tarefa saved = repository.saveAndFlush(tarefa);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Tarefa::getCodigo, Tarefa::getStatus, Tarefa::getTipo)
                .containsExactly("GM-101", Tarefa.StatusTarefa.EM_ANDAMENTO, Tarefa.TipoTarefa.STORY);
    }

    @Test
    @DisplayName("Deve filtrar tarefas bloqueadas e ordenar com paginação")
    void deveFiltrarEPaginarTarefas() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);

        Tarefa t1 = new Tarefa();
        t1.setProjeto(projeto);
        t1.setCodigo("GM-2");
        t1.setTitulo("Livre");
        t1.setBloqueada(false);
        t1.setCriadoEm(FIXED_NOW);
        repository.save(t1);

        Tarefa t2 = new Tarefa();
        t2.setProjeto(projeto);
        t2.setCodigo("GM-1");
        t2.setTitulo("Bloqueada");
        t2.setBloqueada(true);
        t2.setMotivoBloqueio("Aguardando API");
        t2.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(t2);

        // Stub

        // Act
        var page = repository.findAll(
                (root, q, cb) -> cb.isTrue(root.get("bloqueada")),
                PageRequest.of(0, 10, Sort.by("codigo").ascending()));

        // Assert
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent()).extracting(Tarefa::getCodigo).containsExactly("GM-1");
    }

    @Test
    @DisplayName("Deve impedir código de tarefa duplicado no mesmo projeto")
    void deveImpedirCodigoDuplicadoNoProjeto() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);

        Tarefa t1 = new Tarefa();
        t1.setProjeto(projeto);
        t1.setCodigo("GM-DUP");
        t1.setTitulo("Um");
        t1.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(t1);

        Tarefa t2 = new Tarefa();
        t2.setProjeto(projeto);
        t2.setCodigo("GM-DUP");
        t2.setTitulo("Dois");
        t2.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(t2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
