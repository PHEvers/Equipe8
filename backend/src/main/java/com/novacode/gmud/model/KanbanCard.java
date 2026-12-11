package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "kanban_card", uniqueConstraints = {
        @UniqueConstraint(name = "uk_kanban_card_tarefa", columnNames = {"board_id", "tarefa_id"})
})
public class KanbanCard {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "board_id", nullable = false)
    private KanbanBoard board;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coluna_id", nullable = false)
    private KanbanColuna coluna;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tarefa_id", nullable = false)
    private Tarefa tarefa;

    @Column(name = "posicao", nullable = false, precision = 12, scale = 2)
    private BigDecimal posicao = BigDecimal.ONE;

    @Column(name = "data_entrada_coluna", nullable = false)
    private OffsetDateTime dataEntradaColuna;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em")
    private OffsetDateTime atualizadoEm;

    @OneToMany(mappedBy = "card", fetch = FetchType.LAZY)
    private List<KanbanCardHistorico> historico = new ArrayList<>();

    @OneToMany(mappedBy = "card", fetch = FetchType.LAZY)
    private List<KanbanCardComentario> comentarios = new ArrayList<>();

    public KanbanCard() {
    }

    public KanbanCard(UUID id, KanbanBoard board, KanbanColuna coluna, Tarefa tarefa, BigDecimal posicao,
                      OffsetDateTime dataEntradaColuna, OffsetDateTime criadoEm, OffsetDateTime atualizadoEm) {
        this.id = id;
        this.board = board;
        this.coluna = coluna;
        this.tarefa = tarefa;
        this.posicao = posicao != null ? posicao : BigDecimal.ONE;
        this.dataEntradaColuna = dataEntradaColuna;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public KanbanBoard getBoard() { return board; }
    public void setBoard(KanbanBoard board) { this.board = board; }
    public KanbanColuna getColuna() { return coluna; }
    public void setColuna(KanbanColuna coluna) { this.coluna = coluna; }
    public Tarefa getTarefa() { return tarefa; }
    public void setTarefa(Tarefa tarefa) { this.tarefa = tarefa; }
    public BigDecimal getPosicao() { return posicao; }
    public void setPosicao(BigDecimal posicao) { this.posicao = posicao; }
    public OffsetDateTime getDataEntradaColuna() { return dataEntradaColuna; }
    public void setDataEntradaColuna(OffsetDateTime dataEntradaColuna) { this.dataEntradaColuna = dataEntradaColuna; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }
    public OffsetDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(OffsetDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    public List<KanbanCardHistorico> getHistorico() { return historico; }
    public void setHistorico(List<KanbanCardHistorico> historico) { this.historico = historico; }
    public List<KanbanCardComentario> getComentarios() { return comentarios; }
    public void setComentarios(List<KanbanCardComentario> comentarios) { this.comentarios = comentarios; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KanbanCard that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}