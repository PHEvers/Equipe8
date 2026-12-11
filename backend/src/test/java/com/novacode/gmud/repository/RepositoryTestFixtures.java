package com.novacode.gmud.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.Cliente;
import com.novacode.gmud.model.Contrato;
import com.novacode.gmud.model.Epico;
import com.novacode.gmud.model.Equipe;
import com.novacode.gmud.model.Integracao;
import com.novacode.gmud.model.KanbanBoard;
import com.novacode.gmud.model.KanbanCard;
import com.novacode.gmud.model.KanbanCardLabel;
import com.novacode.gmud.model.KanbanColuna;
import com.novacode.gmud.model.Permissao;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.Role;
import com.novacode.gmud.model.Sprint;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.model.TimerSessao;
import com.novacode.gmud.model.Timesheet;
import com.novacode.gmud.model.UnidadeNegocio;

final class RepositoryTestFixtures {

    static final OffsetDateTime FIXED_NOW = OffsetDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneOffset.UTC);
    private static final AtomicInteger SEQ = new AtomicInteger(1);

    private RepositoryTestFixtures() {
    }

    static int nextSeq() {
        return SEQ.getAndIncrement();
    }

    static UnidadeNegocio persistUnidade(TestEntityManager em) {
        int n = nextSeq();
        UnidadeNegocio unidade = new UnidadeNegocio();
        unidade.setCodigo("UN-" + n);
        unidade.setNome("Unidade " + n);
        unidade.setAtivo(true);
        unidade.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(unidade);
    }

    static AppUser persistUser(TestEntityManager em) {
        int n = nextSeq();
        AppUser user = new AppUser();
        user.setUsername("user." + n);
        user.setEmail("user." + n + "@gmud.local");
        user.setPassword("hash-" + n);
        user.setFullName("Usuário Teste " + n);
        user.setCapacidadeSemanalHoras(new BigDecimal("40.00"));
        user.setEnabled(true);
        user.setMfaEnabled(false);
        user.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(user);
    }

    static Role persistRole(TestEntityManager em) {
        int n = nextSeq();
        Role role = new Role();
        role.setRoleName("ROLE_TEST_" + n);
        role.setDescription("Role " + n);
        role.setEnabled(true);
        return em.persistFlushFind(role);
    }

    static Permissao persistPermissao(TestEntityManager em) {
        int n = nextSeq();
        Permissao permissao = new Permissao();
        permissao.setCodigo("PERM_" + n);
        permissao.setDescricao("Permissão " + n);
        permissao.setEnabled(true);
        return em.persistFlushFind(permissao);
    }

    static Equipe persistEquipe(TestEntityManager em, UnidadeNegocio unidade) {
        int n = nextSeq();
        Equipe equipe = new Equipe();
        equipe.setUnidadeNegocio(unidade);
        equipe.setCodigo("EQ-" + n);
        equipe.setNome("Equipe " + n);
        equipe.setAtivo(true);
        equipe.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(equipe);
    }

    static Cliente persistCliente(TestEntityManager em) {
        int n = nextSeq();
        Cliente cliente = new Cliente();
        cliente.setCodigo("CLI-" + n);
        cliente.setNome("Cliente " + n);
        cliente.setAtivo(true);
        cliente.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(cliente);
    }

    static Contrato persistContrato(TestEntityManager em, Cliente cliente) {
        int n = nextSeq();
        Contrato contrato = new Contrato();
        contrato.setCliente(cliente);
        contrato.setCodigo("CTR-" + n);
        contrato.setNome("Contrato " + n);
        contrato.setModeloCobranca(Contrato.ModeloCobranca.TIME_MATERIAL);
        contrato.setDataInicio(LocalDate.of(2026, 1, 1));
        contrato.setMoeda("BRL");
        contrato.setAtivo(true);
        contrato.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(contrato);
    }

    static Projeto persistProjeto(TestEntityManager em, UnidadeNegocio unidade) {
        int n = nextSeq();
        Projeto projeto = new Projeto();
        projeto.setUnidadeNegocio(unidade);
        projeto.setCodigo("PRJ-" + n);
        projeto.setNome("Projeto " + n);
        projeto.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(projeto);
    }

    static Epico persistEpico(TestEntityManager em, Projeto projeto) {
        int n = nextSeq();
        Epico epico = new Epico();
        epico.setProjeto(projeto);
        epico.setCodigo("EP-" + n);
        epico.setNome("Épico " + n);
        epico.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(epico);
    }

    static Sprint persistSprint(TestEntityManager em, UnidadeNegocio unidade) {
        int n = nextSeq();
        Sprint sprint = new Sprint();
        sprint.setUnidadeNegocio(unidade);
        sprint.setNome("Sprint " + n);
        sprint.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(sprint);
    }

    static Integracao persistIntegracao(TestEntityManager em) {
        int n = nextSeq();
        Integracao integracao = new Integracao();
        integracao.setNome("Integração " + n);
        integracao.setTipo("ISSUE_TRACKER");
        integracao.setSistema("JIRA");
        integracao.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(integracao);
    }

    static KanbanBoard persistBoard(TestEntityManager em, UnidadeNegocio unidade) {
        int n = nextSeq();
        KanbanBoard board = new KanbanBoard();
        board.setUnidadeNegocio(unidade);
        board.setCodigo("BRD-" + n);
        board.setNome("Board " + n);
        board.setTipo(KanbanBoard.TipoBoard.TEAM);
        board.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(board);
    }

    static KanbanColuna persistColuna(TestEntityManager em, KanbanBoard board, int posicao) {
        int n = nextSeq();
        KanbanColuna coluna = new KanbanColuna();
        coluna.setBoard(board);
        coluna.setCodigo("COL-" + n);
        coluna.setNome("Coluna " + n);
        coluna.setCategoria(KanbanColuna.CategoriaColuna.TODO);
        coluna.setTipoColuna(KanbanColuna.TipoColuna.TRABALHO);
        coluna.setPosicao(posicao);
        coluna.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(coluna);
    }

    static Tarefa persistTarefa(TestEntityManager em, Projeto projeto) {
        int n = nextSeq();
        Tarefa tarefa = new Tarefa();
        tarefa.setProjeto(projeto);
        tarefa.setCodigo("TSK-" + n);
        tarefa.setTitulo("Tarefa " + n);
        tarefa.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(tarefa);
    }

    static KanbanCard persistCard(TestEntityManager em, KanbanBoard board, KanbanColuna coluna, Tarefa tarefa) {
        KanbanCard card = new KanbanCard();
        card.setBoard(board);
        card.setColuna(coluna);
        card.setTarefa(tarefa);
        card.setPosicao(BigDecimal.ONE);
        card.setDataEntradaColuna(FIXED_NOW);
        card.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(card);
    }

    static KanbanCardLabel persistLabel(TestEntityManager em, KanbanBoard board) {
        int n = nextSeq();
        KanbanCardLabel label = new KanbanCardLabel();
        label.setBoard(board);
        label.setNome("Label " + n);
        label.setCor("#FF0000");
        return em.persistFlushFind(label);
    }

    static TimerSessao persistTimerSessao(TestEntityManager em, AppUser user, Tarefa tarefa) {
        TimerSessao sessao = new TimerSessao();
        sessao.setUser(user);
        sessao.setTarefa(tarefa);
        sessao.setIniciadoEm(FIXED_NOW);
        sessao.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(sessao);
    }

    static Timesheet persistTimesheet(TestEntityManager em, AppUser user) {
        int n = nextSeq();
        Timesheet timesheet = new Timesheet();
        timesheet.setUser(user);
        timesheet.setPeriodoInicio(LocalDate.of(2026, 1, 1).plusDays(n * 14L));
        timesheet.setPeriodoFim(LocalDate.of(2026, 1, 1).plusDays(n * 14L + 6));
        timesheet.setCriadoEm(FIXED_NOW);
        return em.persistFlushFind(timesheet);
    }
}
