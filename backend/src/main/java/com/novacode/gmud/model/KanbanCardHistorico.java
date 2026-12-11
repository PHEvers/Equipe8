package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "kanban_card_historico")
public class KanbanCardHistorico {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private KanbanCard card;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coluna_origem_id")
    private KanbanColuna colunaOrigem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coluna_destino_id", nullable = false)
    private KanbanColuna colunaDestino;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private AppUser usuario;

    @Column(name = "movimentado_em", nullable = false)
    private OffsetDateTime movimentadoEm;

    @Column(name = "tempo_na_coluna_minutos")
    private Integer tempoNaColunaMinutos;

    public KanbanCardHistorico() {
    }

    public KanbanCardHistorico(UUID id, KanbanCard card, KanbanColuna colunaOrigem, KanbanColuna colunaDestino,
                               AppUser usuario, OffsetDateTime movimentadoEm, Integer tempoNaColunaMinutos) {
        this.id = id;
        this.card = card;
        this.colunaOrigem = colunaOrigem;
        this.colunaDestino = colunaDestino;
        this.usuario = usuario;
        this.movimentadoEm = movimentadoEm;
        this.tempoNaColunaMinutos = tempoNaColunaMinutos;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public KanbanCard getCard() { return card; }
    public void setCard(KanbanCard card) { this.card = card; }
    public KanbanColuna getColunaOrigem() { return colunaOrigem; }
    public void setColunaOrigem(KanbanColuna colunaOrigem) { this.colunaOrigem = colunaOrigem; }
    public KanbanColuna getColunaDestino() { return colunaDestino; }
    public void setColunaDestino(KanbanColuna colunaDestino) { this.colunaDestino = colunaDestino; }
    public AppUser getUsuario() { return usuario; }
    public void setUsuario(AppUser usuario) { this.usuario = usuario; }
    public OffsetDateTime getMovimentadoEm() { return movimentadoEm; }
    public void setMovimentadoEm(OffsetDateTime movimentadoEm) { this.movimentadoEm = movimentadoEm; }
    public Integer getTempoNaColunaMinutos() { return tempoNaColunaMinutos; }
    public void setTempoNaColunaMinutos(Integer tempoNaColunaMinutos) { this.tempoNaColunaMinutos = tempoNaColunaMinutos; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KanbanCardHistorico that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}