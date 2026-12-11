package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "timesheet", uniqueConstraints = {
        @UniqueConstraint(name = "uk_timesheet_periodo", columnNames = {"user_id", "periodo_inicio", "periodo_fim"})
})
public class Timesheet {

    public enum StatusTimesheet {
        DRAFT, SUBMITTED, APPROVED, REJECTED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "periodo_inicio", nullable = false)
    private LocalDate periodoInicio;

    @Column(name = "periodo_fim", nullable = false)
    private LocalDate periodoFim;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusTimesheet status = StatusTimesheet.DRAFT;

    @Column(name = "submetido_em")
    private OffsetDateTime submetidoEm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aprovado_por")
    private AppUser aprovadoPor;

    @Column(name = "aprovado_em")
    private OffsetDateTime aprovadoEm;

    @Column(name = "observacao_aprovacao", columnDefinition = "TEXT")
    private String observacaoAprovacao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em")
    private OffsetDateTime atualizadoEm;

    @OneToMany(mappedBy = "timesheet", fetch = FetchType.LAZY)
    private List<TimesheetItem> itens = new ArrayList<>();

    public Timesheet() {
    }

    public Timesheet(UUID id, AppUser user, LocalDate periodoInicio, LocalDate periodoFim, StatusTimesheet status,
                     OffsetDateTime submetidoEm, AppUser aprovadoPor, OffsetDateTime aprovadoEm,
                     String observacaoAprovacao, OffsetDateTime criadoEm, OffsetDateTime atualizadoEm) {
        this.id = id;
        this.user = user;
        this.periodoInicio = periodoInicio;
        this.periodoFim = periodoFim;
        this.status = status != null ? status : StatusTimesheet.DRAFT;
        this.submetidoEm = submetidoEm;
        this.aprovadoPor = aprovadoPor;
        this.aprovadoEm = aprovadoEm;
        this.observacaoAprovacao = observacaoAprovacao;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public LocalDate getPeriodoInicio() { return periodoInicio; }
    public void setPeriodoInicio(LocalDate periodoInicio) { this.periodoInicio = periodoInicio; }
    public LocalDate getPeriodoFim() { return periodoFim; }
    public void setPeriodoFim(LocalDate periodoFim) { this.periodoFim = periodoFim; }
    public StatusTimesheet getStatus() { return status; }
    public void setStatus(StatusTimesheet status) { this.status = status; }
    public OffsetDateTime getSubmetidoEm() { return submetidoEm; }
    public void setSubmetidoEm(OffsetDateTime submetidoEm) { this.submetidoEm = submetidoEm; }
    public AppUser getAprovadoPor() { return aprovadoPor; }
    public void setAprovadoPor(AppUser aprovadoPor) { this.aprovadoPor = aprovadoPor; }
    public OffsetDateTime getAprovadoEm() { return aprovadoEm; }
    public void setAprovadoEm(OffsetDateTime aprovadoEm) { this.aprovadoEm = aprovadoEm; }
    public String getObservacaoAprovacao() { return observacaoAprovacao; }
    public void setObservacaoAprovacao(String observacaoAprovacao) { this.observacaoAprovacao = observacaoAprovacao; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }
    public OffsetDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(OffsetDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    public List<TimesheetItem> getItens() { return itens; }
    public void setItens(List<TimesheetItem> itens) { this.itens = itens; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Timesheet that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}