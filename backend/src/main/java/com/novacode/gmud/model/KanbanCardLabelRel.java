package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "kanban_card_label_rel", uniqueConstraints = {
        @UniqueConstraint(name = "uk_kanban_card_label", columnNames = {"card_id", "label_id"})
})
public class KanbanCardLabelRel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private KanbanCard card;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "label_id", nullable = false)
    private KanbanCardLabel label;

    public KanbanCardLabelRel() {
    }

    public KanbanCardLabelRel(UUID id, KanbanCard card, KanbanCardLabel label) {
        this.id = id;
        this.card = card;
        this.label = label;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public KanbanCard getCard() { return card; }
    public void setCard(KanbanCard card) { this.card = card; }
    public KanbanCardLabel getLabel() { return label; }
    public void setLabel(KanbanCardLabel label) { this.label = label; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KanbanCardLabelRel that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}