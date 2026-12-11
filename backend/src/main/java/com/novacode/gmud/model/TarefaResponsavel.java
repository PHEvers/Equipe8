package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "tarefa_responsavel", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tarefa_responsavel", columnNames = {"tarefa_id", "user_id", "papel_tarefa"})
})
public class TarefaResponsavel {

    public enum PapelTarefa {
        RESPONSAVEL, QA_TESTER, REVISOR
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tarefa_id", nullable = false)
    private Tarefa tarefa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Enumerated(EnumType.STRING)
    @Column(name = "papel_tarefa", nullable = false, length = 30)
    private PapelTarefa papelTarefa = PapelTarefa.RESPONSAVEL;

    @Column(name = "responsavel_principal", nullable = false)
    private Boolean responsavelPrincipal = false;

    @Column(name = "atribuido_em", nullable = false, updatable = false)
    private OffsetDateTime atribuidoEm;

    public TarefaResponsavel() {
    }

    public TarefaResponsavel(UUID id, Tarefa tarefa, AppUser user, PapelTarefa papelTarefa,
                             Boolean responsavelPrincipal, OffsetDateTime atribuidoEm) {
        this.id = id;
        this.tarefa = tarefa;
        this.user = user;
        this.papelTarefa = papelTarefa != null ? papelTarefa : PapelTarefa.RESPONSAVEL;
        this.responsavelPrincipal = responsavelPrincipal != null ? responsavelPrincipal : false;
        this.atribuidoEm = atribuidoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Tarefa getTarefa() { return tarefa; }
    public void setTarefa(Tarefa tarefa) { this.tarefa = tarefa; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public PapelTarefa getPapelTarefa() { return papelTarefa; }
    public void setPapelTarefa(PapelTarefa papelTarefa) { this.papelTarefa = papelTarefa; }
    public Boolean getResponsavelPrincipal() { return responsavelPrincipal; }
    public void setResponsavelPrincipal(Boolean responsavelPrincipal) { this.responsavelPrincipal = responsavelPrincipal; }
    public OffsetDateTime getAtribuidoEm() { return atribuidoEm; }
    public void setAtribuidoEm(OffsetDateTime atribuidoEm) { this.atribuidoEm = atribuidoEm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TarefaResponsavel that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}