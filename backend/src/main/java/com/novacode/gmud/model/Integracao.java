package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "integracao")
public class Integracao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidade_negocio_id")
    private UnidadeNegocio unidadeNegocio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipe_id")
    private Equipe equipe;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "tipo", nullable = false, length = 50)
    private String tipo;

    @Column(name = "sistema", nullable = false, length = 50)
    private String sistema;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "ultima_sincronizacao")
    private OffsetDateTime ultimaSincronizacao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @OneToMany(mappedBy = "integracao", fetch = FetchType.LAZY)
    private List<Sincronizacao> sincronizacoes = new ArrayList<>();

    public Integracao() {
    }

    public Integracao(UUID id, UnidadeNegocio unidadeNegocio, Equipe equipe, String nome, String tipo,
                      String sistema, String descricao, Boolean ativo, OffsetDateTime ultimaSincronizacao,
                      OffsetDateTime criadoEm) {
        this.id = id;
        this.unidadeNegocio = unidadeNegocio;
        this.equipe = equipe;
        this.nome = nome;
        this.tipo = tipo;
        this.sistema = sistema;
        this.descricao = descricao;
        this.ativo = ativo != null ? ativo : true;
        this.ultimaSincronizacao = ultimaSincronizacao;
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
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getSistema() { return sistema; }
    public void setSistema(String sistema) { this.sistema = sistema; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public OffsetDateTime getUltimaSincronizacao() { return ultimaSincronizacao; }
    public void setUltimaSincronizacao(OffsetDateTime ultimaSincronizacao) { this.ultimaSincronizacao = ultimaSincronizacao; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }
    public List<Sincronizacao> getSincronizacoes() { return sincronizacoes; }
    public void setSincronizacoes(List<Sincronizacao> sincronizacoes) { this.sincronizacoes = sincronizacoes; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Integracao that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}