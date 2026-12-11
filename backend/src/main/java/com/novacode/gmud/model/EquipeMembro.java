package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "equipe_membro", uniqueConstraints = {
        @UniqueConstraint(name = "uk_equipe_membro", columnNames = {"equipe_id", "user_id"})
})
public class EquipeMembro {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipe_id", nullable = false)
    private Equipe equipe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "data_entrada", nullable = false)
    private LocalDate dataEntrada;

    @Column(name = "data_saida")
    private LocalDate dataSaida;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    public EquipeMembro() {
    }

    public EquipeMembro(UUID id, Equipe equipe, AppUser user, LocalDate dataEntrada, LocalDate dataSaida, Boolean ativo) {
        this.id = id;
        this.equipe = equipe;
        this.user = user;
        this.dataEntrada = dataEntrada;
        this.dataSaida = dataSaida;
        this.ativo = ativo != null ? ativo : true;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Equipe getEquipe() { return equipe; }
    public void setEquipe(Equipe equipe) { this.equipe = equipe; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public LocalDate getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(LocalDate dataEntrada) { this.dataEntrada = dataEntrada; }
    public LocalDate getDataSaida() { return dataSaida; }
    public void setDataSaida(LocalDate dataSaida) { this.dataSaida = dataSaida; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EquipeMembro that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}