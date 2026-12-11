package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "tarefa", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tarefa_codigo_projeto", columnNames = {"projeto_id", "codigo"})
})
public class Tarefa {

    public enum StatusTarefa {
        BACKLOG, A_FAZER, EM_ANDAMENTO, EM_REVISAO, BLOQUEADA, CONCLUIDA, CANCELADA
    }

    public enum TipoTarefa {
        TASK, STORY, BUG, FEATURE, SPIKE, SUBTASK, MELHORIA, CHAMADO, SUPORTE
    }

    public enum PrioridadeTarefa {
        BAIXA, MEDIA, ALTA, CRITICA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projeto_id", nullable = false)
    private Projeto projeto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "epico_id")
    private Epico epico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sprint_id")
    private Sprint sprint;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "integracao_id")
    private Integracao integracao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tarefa_predecessora_id")
    private Tarefa tarefaPredecessora;

    @Column(name = "codigo", nullable = false, length = 50)
    private String codigo;

    @Column(name = "wbs", length = 30)
    private String wbs;

    @Column(name = "identificador_externo", length = 150)
    private String identificadorExterno;

    @Column(name = "titulo", nullable = false, length = 255)
    private String titulo;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "resumo_ia", columnDefinition = "TEXT")
    private String resumoIa;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusTarefa status = StatusTarefa.BACKLOG;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    private TipoTarefa tipo = TipoTarefa.TASK;

    @Enumerated(EnumType.STRING)
    @Column(name = "prioridade", nullable = false, length = 20)
    private PrioridadeTarefa prioridade = PrioridadeTarefa.MEDIA;

    @Column(name = "story_points")
    private Integer storyPoints;

    @Column(name = "estimativa_minutos")
    private Integer estimativaMinutos;

    @Column(name = "duracao_dias_uteis")
    private Integer duracaoDiasUteis;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "data_previsao")
    private LocalDate dataPrevisao;

    @Column(name = "data_conclusao")
    private LocalDate dataConclusao;

    @Column(name = "percentual_conclusao", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualConclusao = BigDecimal.ZERO;

    @Column(name = "bloqueada", nullable = false)
    private Boolean bloqueada = false;

    @Column(name = "motivo_bloqueio", columnDefinition = "TEXT")
    private String motivoBloqueio;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em")
    private OffsetDateTime atualizadoEm;

    @OneToMany(mappedBy = "tarefa", fetch = FetchType.LAZY)
    private List<TarefaResponsavel> responsaveis = new ArrayList<>();

    public Tarefa() {
    }

    public Tarefa(UUID id, Projeto projeto, Epico epico, Sprint sprint, Integracao integracao,
                  Tarefa tarefaPredecessora, String codigo, String wbs, String identificadorExterno,
                  String titulo, String descricao, String resumoIa, StatusTarefa status, TipoTarefa tipo,
                  PrioridadeTarefa prioridade, Integer storyPoints, Integer estimativaMinutos,
                  Integer duracaoDiasUteis, LocalDate dataInicio, LocalDate dataPrevisao, LocalDate dataConclusao,
                  BigDecimal percentualConclusao, Boolean bloqueada, String motivoBloqueio,
                  OffsetDateTime criadoEm, OffsetDateTime atualizadoEm) {
        this.id = id;
        this.projeto = projeto;
        this.epico = epico;
        this.sprint = sprint;
        this.integracao = integracao;
        this.tarefaPredecessora = tarefaPredecessora;
        this.codigo = codigo;
        this.wbs = wbs;
        this.identificadorExterno = identificadorExterno;
        this.titulo = titulo;
        this.descricao = descricao;
        this.resumoIa = resumoIa;
        this.status = status != null ? status : StatusTarefa.BACKLOG;
        this.tipo = tipo != null ? tipo : TipoTarefa.TASK;
        this.prioridade = prioridade != null ? prioridade : PrioridadeTarefa.MEDIA;
        this.storyPoints = storyPoints;
        this.estimativaMinutos = estimativaMinutos;
        this.duracaoDiasUteis = duracaoDiasUteis;
        this.dataInicio = dataInicio;
        this.dataPrevisao = dataPrevisao;
        this.dataConclusao = dataConclusao;
        this.percentualConclusao = percentualConclusao != null ? percentualConclusao : BigDecimal.ZERO;
        this.bloqueada = bloqueada != null ? bloqueada : false;
        this.motivoBloqueio = motivoBloqueio;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }
    public Epico getEpico() { return epico; }
    public void setEpico(Epico epico) { this.epico = epico; }
    public Sprint getSprint() { return sprint; }
    public void setSprint(Sprint sprint) { this.sprint = sprint; }
    public Integracao getIntegracao() { return integracao; }
    public void setIntegracao(Integracao integracao) { this.integracao = integracao; }
    public Tarefa getTarefaPredecessora() { return tarefaPredecessora; }
    public void setTarefaPredecessora(Tarefa tarefaPredecessora) { this.tarefaPredecessora = tarefaPredecessora; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getWbs() { return wbs; }
    public void setWbs(String wbs) { this.wbs = wbs; }
    public String getIdentificadorExterno() { return identificadorExterno; }
    public void setIdentificadorExterno(String identificadorExterno) { this.identificadorExterno = identificadorExterno; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getResumoIa() { return resumoIa; }
    public void setResumoIa(String resumoIa) { this.resumoIa = resumoIa; }
    public StatusTarefa getStatus() { return status; }
    public void setStatus(StatusTarefa status) { this.status = status; }
    public TipoTarefa getTipo() { return tipo; }
    public void setTipo(TipoTarefa tipo) { this.tipo = tipo; }
    public PrioridadeTarefa getPrioridade() { return prioridade; }
    public void setPrioridade(PrioridadeTarefa prioridade) { this.prioridade = prioridade; }
    public Integer getStoryPoints() { return storyPoints; }
    public void setStoryPoints(Integer storyPoints) { this.storyPoints = storyPoints; }
    public Integer getEstimativaMinutos() { return estimativaMinutos; }
    public void setEstimativaMinutos(Integer estimativaMinutos) { this.estimativaMinutos = estimativaMinutos; }
    public Integer getDuracaoDiasUteis() { return duracaoDiasUteis; }
    public void setDuracaoDiasUteis(Integer duracaoDiasUteis) { this.duracaoDiasUteis = duracaoDiasUteis; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataPrevisao() { return dataPrevisao; }
    public void setDataPrevisao(LocalDate dataPrevisao) { this.dataPrevisao = dataPrevisao; }
    public LocalDate getDataConclusao() { return dataConclusao; }
    public void setDataConclusao(LocalDate dataConclusao) { this.dataConclusao = dataConclusao; }
    public BigDecimal getPercentualConclusao() { return percentualConclusao; }
    public void setPercentualConclusao(BigDecimal percentualConclusao) { this.percentualConclusao = percentualConclusao; }
    public Boolean getBloqueada() { return bloqueada; }
    public void setBloqueada(Boolean bloqueada) { this.bloqueada = bloqueada; }
    public String getMotivoBloqueio() { return motivoBloqueio; }
    public void setMotivoBloqueio(String motivoBloqueio) { this.motivoBloqueio = motivoBloqueio; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }
    public OffsetDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(OffsetDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    public List<TarefaResponsavel> getResponsaveis() { return responsaveis; }
    public void setResponsaveis(List<TarefaResponsavel> responsaveis) { this.responsaveis = responsaveis; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tarefa tarefa)) return false;
        return Objects.equals(id, tarefa.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}