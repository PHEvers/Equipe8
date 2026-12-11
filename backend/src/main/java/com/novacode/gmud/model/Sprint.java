package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "sprint", uniqueConstraints = {
        @UniqueConstraint(name = "uk_sprint_unidade_nome", columnNames = {"unidade_negocio_id", "nome"})
})
public class Sprint {

    public enum StatusSprint {
        BACKLOG, PLANEJADA, EM_ANDAMENTO, CONCLUIDA, CANCELADA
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

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "objetivo", columnDefinition = "TEXT")
    private String objetivo;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    @Column(name = "capacidade_pontos", nullable = false)
    private Integer capacidadePontos = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusSprint status = StatusSprint.PLANEJADA;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @OneToMany(mappedBy = "sprint", fetch = FetchType.LAZY)
    private List<Tarefa> tarefas = new ArrayList<>();

    public Sprint() {
    }

    public Sprint(UUID id, UnidadeNegocio unidadeNegocio, Equipe equipe, String nome, String objetivo,
                  LocalDate dataInicio, LocalDate dataFim, Integer capacidadePontos, StatusSprint status,
                  OffsetDateTime criadoEm) {
        this.id = id;
        this.unidadeNegocio = unidadeNegocio;
        this.equipe = equipe;
        this.nome = nome;
        this.objetivo = objetivo;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.capacidadePontos = capacidadePontos != null ? capacidadePontos : 0;
        this.status = status != null ? status : StatusSprint.PLANEJADA;
        this.criadoEm = criadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UnidadeNegocio getUnidadeNegocio() { return unidadeNegocio; }
    public void setUnidadeNegocio(UnidadeNegocio unidadeNegocio) { this.unidadeNegocio = unidadeNegocio; }
    public Equipe getEquipe() { return equipe; }
    public void setEquipe(Equipe equipe) { this.equipe = equipe; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getObjetivo() { return objetivo; }
    public void setObjetivo(String objetivo) { this.objetivo = objetivo; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public Integer getCapacidadePontos() { return capacidadePontos; }
    public void setCapacidadePontos(Integer capacidadePontos) { this.capacidadePontos = capacidadePontos; }
    public StatusSprint getStatus() { return status; }
    public void setStatus(StatusSprint status) { this.status = status; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }
    public List<Tarefa> getTarefas() { return tarefas; }
    public void setTarefas(List<Tarefa> tarefas) { this.tarefas = tarefas; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sprint sprint)) return false;
        return Objects.equals(id, sprint.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}