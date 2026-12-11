package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "kanban_card_label", uniqueConstraints = {
        @UniqueConstraint(name = "uk_card_label_nome", columnNames = {"board_id", "nome"})
})
public class KanbanCardLabel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "board_id", nullable = false)
    private KanbanBoard board;

    @Column(name = "nome", nullable = false, length = 80)
    private String nome;

    @Column(name = "cor", length = 20)
    private String cor;

    public KanbanCardLabel() {
    }

    public KanbanCardLabel(UUID id, KanbanBoard board, String nome, String cor) {
        this.id = id;
        this.board = board;
        this.nome = nome;
        this.cor = cor;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public KanbanBoard getBoard() { return board; }
    public void setBoard(KanbanBoard board) { this.board = board; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KanbanCardLabel that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}