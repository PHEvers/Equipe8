package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "timer_pausa")
public class TimerPausa {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "timer_sessao_id", nullable = false)
    private TimerSessao timerSessao;

    @Column(name = "inicio", nullable = false)
    private OffsetDateTime inicio;

    @Column(name = "fim")
    private OffsetDateTime fim;

    public TimerPausa() {
    }

    public TimerPausa(UUID id, TimerSessao timerSessao, OffsetDateTime inicio, OffsetDateTime fim) {
        this.id = id;
        this.timerSessao = timerSessao;
        this.inicio = inicio;
        this.fim = fim;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public TimerSessao getTimerSessao() { return timerSessao; }
    public void setTimerSessao(TimerSessao timerSessao) { this.timerSessao = timerSessao; }
    public OffsetDateTime getInicio() { return inicio; }
    public void setInicio(OffsetDateTime inicio) { this.inicio = inicio; }
    public OffsetDateTime getFim() { return fim; }
    public void setFim(OffsetDateTime fim) { this.fim = fim; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimerPausa that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}