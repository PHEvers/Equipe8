package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "timesheet_item")
public class TimesheetItem {

    public enum AtividadeTimesheet {
        DEVELOPMENT, MEETING, CODE_REVIEW, TESTING, SUPPORT, RESEARCH, PLANNING, TRAINING, OTHER
    }

    public enum TipoJornada {
        NORMAL, HORA_EXTRA, PLANTAO
    }

    public enum StatusTimesheetItem {
        PENDING, APPROVED, REJECTED, PAID
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "timesheet_id", nullable = false)
    private Timesheet timesheet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tarefa_id")
    private Tarefa tarefa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_id")
    private Projeto projeto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrato_id")
    private Contrato contrato;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alocacao_id")
    private AlocacaoProfissional alocacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unidade_negocio_id", nullable = false)
    private UnidadeNegocio unidadeNegocio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "timer_sessao_id")
    private TimerSessao timerSessao;

    @Column(name = "data_trabalho", nullable = false)
    private LocalDate dataTrabalho;

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "hora_fim")
    private LocalTime horaFim;

    @Column(name = "pausa_minutos", nullable = false)
    private Integer pausaMinutos = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "atividade", nullable = false, length = 30)
    private AtividadeTimesheet atividade = AtividadeTimesheet.DEVELOPMENT;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_jornada", nullable = false, length = 20)
    private TipoJornada tipoJornada = TipoJornada.NORMAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusTimesheetItem status = StatusTimesheetItem.PENDING;

    @Column(name = "descricao", nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "minutos_trabalhados", nullable = false)
    private Integer minutosTrabalhados;

    @Column(name = "minutos_normais", nullable = false)
    private Integer minutosNormais = 0;

    @Column(name = "minutos_extras", nullable = false)
    private Integer minutosExtras = 0;

    @Column(name = "faturavel", nullable = false)
    private Boolean faturavel = true;

    @Column(name = "pago", nullable = false)
    private Boolean pago = false;

    @Column(name = "aprovado", nullable = false)
    private Boolean aprovado = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aprovado_por")
    private AppUser aprovadoPor;

    @Column(name = "aprovado_em")
    private OffsetDateTime aprovadoEm;

    @Column(name = "taxa_hora_aplicada", precision = 12, scale = 2)
    private BigDecimal taxaHoraAplicada;

    @Column(name = "valor_billable", precision = 14, scale = 2, insertable = false, updatable = false)
    private BigDecimal valorBillable;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    public TimesheetItem() {
    }

    public TimesheetItem(UUID id, Timesheet timesheet, Tarefa tarefa, Projeto projeto, Contrato contrato,
                         AlocacaoProfissional alocacao, UnidadeNegocio unidadeNegocio, TimerSessao timerSessao,
                         LocalDate dataTrabalho, LocalTime horaInicio, LocalTime horaFim, Integer pausaMinutos,
                         AtividadeTimesheet atividade, TipoJornada tipoJornada, StatusTimesheetItem status,
                         String descricao, String observacoes, Integer minutosTrabalhados, Integer minutosNormais,
                         Integer minutosExtras, Boolean faturavel, Boolean pago, Boolean aprovado,
                         AppUser aprovadoPor, OffsetDateTime aprovadoEm, BigDecimal taxaHoraAplicada,
                         BigDecimal valorBillable, OffsetDateTime criadoEm) {
        this.id = id;
        this.timesheet = timesheet;
        this.tarefa = tarefa;
        this.projeto = projeto;
        this.contrato = contrato;
        this.alocacao = alocacao;
        this.unidadeNegocio = unidadeNegocio;
        this.timerSessao = timerSessao;
        this.dataTrabalho = dataTrabalho;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.pausaMinutos = pausaMinutos != null ? pausaMinutos : 0;
        this.atividade = atividade != null ? atividade : AtividadeTimesheet.DEVELOPMENT;
        this.tipoJornada = tipoJornada != null ? tipoJornada : TipoJornada.NORMAL;
        this.status = status != null ? status : StatusTimesheetItem.PENDING;
        this.descricao = descricao;
        this.observacoes = observacoes;
        this.minutosTrabalhados = minutosTrabalhados;
        this.minutosNormais = minutosNormais != null ? minutosNormais : 0;
        this.minutosExtras = minutosExtras != null ? minutosExtras : 0;
        this.faturavel = faturavel != null ? faturavel : true;
        this.pago = pago != null ? pago : false;
        this.aprovado = aprovado != null ? aprovado : false;
        this.aprovadoPor = aprovadoPor;
        this.aprovadoEm = aprovadoEm;
        this.taxaHoraAplicada = taxaHoraAplicada;
        this.valorBillable = valorBillable;
        this.criadoEm = criadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Timesheet getTimesheet() { return timesheet; }
    public void setTimesheet(Timesheet timesheet) { this.timesheet = timesheet; }
    public Tarefa getTarefa() { return tarefa; }
    public void setTarefa(Tarefa tarefa) { this.tarefa = tarefa; }
    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }
    public Contrato getContrato() { return contrato; }
    public void setContrato(Contrato contrato) { this.contrato = contrato; }
    public AlocacaoProfissional getAlocacao() { return alocacao; }
    public void setAlocacao(AlocacaoProfissional alocacao) { this.alocacao = alocacao; }
    public UnidadeNegocio getUnidadeNegocio() { return unidadeNegocio; }
    public void setUnidadeNegocio(UnidadeNegocio unidadeNegocio) { this.unidadeNegocio = unidadeNegocio; }
    public TimerSessao getTimerSessao() { return timerSessao; }
    public void setTimerSessao(TimerSessao timerSessao) { this.timerSessao = timerSessao; }
    public LocalDate getDataTrabalho() { return dataTrabalho; }
    public void setDataTrabalho(LocalDate dataTrabalho) { this.dataTrabalho = dataTrabalho; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    public LocalTime getHoraFim() { return horaFim; }
    public void setHoraFim(LocalTime horaFim) { this.horaFim = horaFim; }
    public Integer getPausaMinutos() { return pausaMinutos; }
    public void setPausaMinutos(Integer pausaMinutos) { this.pausaMinutos = pausaMinutos; }
    public AtividadeTimesheet getAtividade() { return atividade; }
    public void setAtividade(AtividadeTimesheet atividade) { this.atividade = atividade; }
    public TipoJornada getTipoJornada() { return tipoJornada; }
    public void setTipoJornada(TipoJornada tipoJornada) { this.tipoJornada = tipoJornada; }
    public StatusTimesheetItem getStatus() { return status; }
    public void setStatus(StatusTimesheetItem status) { this.status = status; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public Integer getMinutosTrabalhados() { return minutosTrabalhados; }
    public void setMinutosTrabalhados(Integer minutosTrabalhados) { this.minutosTrabalhados = minutosTrabalhados; }
    public Integer getMinutosNormais() { return minutosNormais; }
    public void setMinutosNormais(Integer minutosNormais) { this.minutosNormais = minutosNormais; }
    public Integer getMinutosExtras() { return minutosExtras; }
    public void setMinutosExtras(Integer minutosExtras) { this.minutosExtras = minutosExtras; }
    public Boolean getFaturavel() { return faturavel; }
    public void setFaturavel(Boolean faturavel) { this.faturavel = faturavel; }
    public Boolean getPago() { return pago; }
    public void setPago(Boolean pago) { this.pago = pago; }
    public Boolean getAprovado() { return aprovado; }
    public void setAprovado(Boolean aprovado) { this.aprovado = aprovado; }
    public AppUser getAprovadoPor() { return aprovadoPor; }
    public void setAprovadoPor(AppUser aprovadoPor) { this.aprovadoPor = aprovadoPor; }
    public OffsetDateTime getAprovadoEm() { return aprovadoEm; }
    public void setAprovadoEm(OffsetDateTime aprovadoEm) { this.aprovadoEm = aprovadoEm; }
    public BigDecimal getTaxaHoraAplicada() { return taxaHoraAplicada; }
    public void setTaxaHoraAplicada(BigDecimal taxaHoraAplicada) { this.taxaHoraAplicada = taxaHoraAplicada; }
    public BigDecimal getValorBillable() { return valorBillable; }
    public void setValorBillable(BigDecimal valorBillable) { this.valorBillable = valorBillable; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimesheetItem that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}