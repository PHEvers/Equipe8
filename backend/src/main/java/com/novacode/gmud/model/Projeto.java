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
@Table(name = "projeto", uniqueConstraints = {
        @UniqueConstraint(name = "uk_projeto_unidade_codigo", columnNames = {"unidade_negocio_id", "codigo"}),
        @UniqueConstraint(name = "uk_projeto_id_unidade", columnNames = {"id", "unidade_negocio_id"})
})
public class Projeto {

    public enum StatusProjeto {
        PLANEJADO, EM_ANDAMENTO, PAUSADO, CONCLUIDO, CANCELADO
    }

    public enum PrioridadeProjeto {
        BAIXA, MEDIA, ALTA, CRITICA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unidade_negocio_id", nullable = false)
    private UnidadeNegocio unidadeNegocio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipe_id")
    private Equipe equipe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrato_id")
    private Contrato contrato;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gestor_id")
    private AppUser gestor;

    @Column(name = "codigo", nullable = false, length = 50)
    private String codigo;

    @Column(name = "centro_custo", length = 50)
    private String centroCusto;

    @Column(name = "nome", nullable = false, length = 200)
    private String nome;

    @Column(name = "objetivo_estrategico", length = 255)
    private String objetivoEstrategico;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusProjeto status = StatusProjeto.PLANEJADO;

    @Enumerated(EnumType.STRING)
    @Column(name = "prioridade", nullable = false, length = 20)
    private PrioridadeProjeto prioridade = PrioridadeProjeto.MEDIA;

    @Column(name = "alinhamento_estrategico_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal alinhamentoEstrategicoPct = new BigDecimal("100.00");

    @Column(name = "percentual_conclusao", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualConclusao = BigDecimal.ZERO;

    @Column(name = "orcamento_previsto", precision = 14, scale = 2)
    private BigDecimal orcamentoPrevisto;

    @Column(name = "margem_prevista_pct", precision = 5, scale = 2)
    private BigDecimal margemPrevistaPct;

    @Column(name = "em_risco", nullable = false)
    private Boolean emRisco = false;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "data_previsao")
    private LocalDate dataPrevisao;

    @Column(name = "data_conclusao")
    private LocalDate dataConclusao;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em")
    private OffsetDateTime atualizadoEm;

    @OneToMany(mappedBy = "projeto", fetch = FetchType.LAZY)
    private List<Epico> epicos = new ArrayList<>();

    @OneToMany(mappedBy = "projeto", fetch = FetchType.LAZY)
    private List<Tarefa> tarefas = new ArrayList<>();

    public Projeto() {
    }

    public Projeto(UUID id, UnidadeNegocio unidadeNegocio, Equipe equipe, Cliente cliente, Contrato contrato,
                   AppUser gestor, String codigo, String centroCusto, String nome, String objetivoEstrategico,
                   String descricao, StatusProjeto status, PrioridadeProjeto prioridade,
                   BigDecimal alinhamentoEstrategicoPct, BigDecimal percentualConclusao, BigDecimal orcamentoPrevisto,
                   BigDecimal margemPrevistaPct, Boolean emRisco, LocalDate dataInicio, LocalDate dataPrevisao,
                   LocalDate dataConclusao, Boolean ativo, OffsetDateTime criadoEm, OffsetDateTime atualizadoEm) {
        this.id = id;
        this.unidadeNegocio = unidadeNegocio;
        this.equipe = equipe;
        this.cliente = cliente;
        this.contrato = contrato;
        this.gestor = gestor;
        this.codigo = codigo;
        this.centroCusto = centroCusto;
        this.nome = nome;
        this.objetivoEstrategico = objetivoEstrategico;
        this.descricao = descricao;
        this.status = status != null ? status : StatusProjeto.PLANEJADO;
        this.prioridade = prioridade != null ? prioridade : PrioridadeProjeto.MEDIA;
        this.alinhamentoEstrategicoPct = alinhamentoEstrategicoPct != null ? alinhamentoEstrategicoPct : new BigDecimal("100.00");
        this.percentualConclusao = percentualConclusao != null ? percentualConclusao : BigDecimal.ZERO;
        this.orcamentoPrevisto = orcamentoPrevisto;
        this.margemPrevistaPct = margemPrevistaPct;
        this.emRisco = emRisco != null ? emRisco : false;
        this.dataInicio = dataInicio;
        this.dataPrevisao = dataPrevisao;
        this.dataConclusao = dataConclusao;
        this.ativo = ativo != null ? ativo : true;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UnidadeNegocio getUnidadeNegocio() { return unidadeNegocio; }
    public void setUnidadeNegocio(UnidadeNegocio unidadeNegocio) { this.unidadeNegocio = unidadeNegocio; }
    public Equipe getEquipe() { return equipe; }
    public void setEquipe(Equipe equipe) { this.equipe = equipe; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Contrato getContrato() { return contrato; }
    public void setContrato(Contrato contrato) { this.contrato = contrato; }
    public AppUser getGestor() { return gestor; }
    public void setGestor(AppUser gestor) { this.gestor = gestor; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getCentroCusto() { return centroCusto; }
    public void setCentroCusto(String centroCusto) { this.centroCusto = centroCusto; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getObjetivoEstrategico() { return objetivoEstrategico; }
    public void setObjetivoEstrategico(String objetivoEstrategico) { this.objetivoEstrategico = objetivoEstrategico; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public StatusProjeto getStatus() { return status; }
    public void setStatus(StatusProjeto status) { this.status = status; }
    public PrioridadeProjeto getPrioridade() { return prioridade; }
    public void setPrioridade(PrioridadeProjeto prioridade) { this.prioridade = prioridade; }
    public BigDecimal getAlinhamentoEstrategicoPct() { return alinhamentoEstrategicoPct; }
    public void setAlinhamentoEstrategicoPct(BigDecimal alinhamentoEstrategicoPct) { this.alinhamentoEstrategicoPct = alinhamentoEstrategicoPct; }
    public BigDecimal getPercentualConclusao() { return percentualConclusao; }
    public void setPercentualConclusao(BigDecimal percentualConclusao) { this.percentualConclusao = percentualConclusao; }
    public BigDecimal getOrcamentoPrevisto() { return orcamentoPrevisto; }
    public void setOrcamentoPrevisto(BigDecimal orcamentoPrevisto) { this.orcamentoPrevisto = orcamentoPrevisto; }
    public BigDecimal getMargemPrevistaPct() { return margemPrevistaPct; }
    public void setMargemPrevistaPct(BigDecimal margemPrevistaPct) { this.margemPrevistaPct = margemPrevistaPct; }
    public Boolean getEmRisco() { return emRisco; }
    public void setEmRisco(Boolean emRisco) { this.emRisco = emRisco; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataPrevisao() { return dataPrevisao; }
    public void setDataPrevisao(LocalDate dataPrevisao) { this.dataPrevisao = dataPrevisao; }
    public LocalDate getDataConclusao() { return dataConclusao; }
    public void setDataConclusao(LocalDate dataConclusao) { this.dataConclusao = dataConclusao; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }
    public OffsetDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(OffsetDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    public List<Epico> getEpicos() { return epicos; }
    public void setEpicos(List<Epico> epicos) { this.epicos = epicos; }
    public List<Tarefa> getTarefas() { return tarefas; }
    public void setTarefas(List<Tarefa> tarefas) { this.tarefas = tarefas; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Projeto projeto)) return false;
        return Objects.equals(id, projeto.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}