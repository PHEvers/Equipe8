package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "timer_sessao")
public class TimerSessao {

    public enum StatusTimer {
        RUNNING, PAUSED, STOPPED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tarefa_id", nullable = false)
    private Tarefa tarefa;

    @Column(name = "iniciado_em", nullable = false)
    private OffsetDateTime iniciadoEm;

    @Column(name = "finalizado_em")
    private OffsetDateTime finalizadoEm;

    @Column(name = "segundos_trabalhados", nullable = false)
    private Integer segundosTrabalhados = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusTimer status = StatusTimer.RUNNING;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @OneToMany(mappedBy = "timerSessao", fetch = FetchType.LAZY)
    private List<TimerPausa> pausas = new ArrayList<>();

    public TimerSessao() {
    }

    public TimerSessao(UUID id, AppUser user, Tarefa tarefa, OffsetDateTime iniciadoEm, OffsetDateTime finalizadoEm,
                       Integer segundosTrabalhados, StatusTimer status, String descricao, OffsetDateTime criadoEm) {
        this.id = id;
        this.user = user;
        this.tarefa = tarefa;
        this.iniciadoEm = iniciadoEm;
        this.finalizadoEm = finalizadoEm;
        this.segundosTrabalhados = segundosTrabalhados != null ? segundosTrabalhados : 0;
        this.status = status != null ? status : StatusTimer.RUNNING;
        this.descricao = descricao;
        this.criadoEm = criadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public Tarefa getTarefa() { return tarefa; }
    public void setTarefa(Tarefa tarefa) { this.tarefa = tarefa; }
    public OffsetDateTime getIniciadoEm() { return iniciadoEm; }
    public void setIniciadoEm(OffsetDateTime iniciadoEm) { this.iniciadoEm = iniciadoEm; }
    public OffsetDateTime getFinalizadoEm() { return finalizadoEm; }
    public void setFinalizadoEm(OffsetDateTime finalizadoEm) { this.finalizadoEm = finalizadoEm; }
    public Integer getSegundosTrabalhados() { return segundosTrabalhados; }
    public void setSegundosTrabalhados(Integer segundosTrabalhados) { this.segundosTrabalhados = segundosTrabalhados; }
    public StatusTimer getStatus() { return status; }
    public void setStatus(StatusTimer status) { this.status = status; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }
    public List<TimerPausa> getPausas() { return pausas; }
    public void setPausas(List<TimerPausa> pausas) { this.pausas = pausas; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimerSessao that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}