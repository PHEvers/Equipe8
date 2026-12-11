package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "unidade_negocio", uniqueConstraints = {
        @UniqueConstraint(name = "uk_unidade_negocio_codigo", columnNames = {"codigo"}),
        @UniqueConstraint(name = "uk_unidade_negocio_nome", columnNames = {"nome"})
})
public class UnidadeNegocio {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "codigo", nullable = false, length = 50)
    private String codigo;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "cidade_uf", length = 100)
    private String cidadeUf;

    @Column(name = "centro_custo_padrao", length = 50)
    private String centroCustoPadrao;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em")
    private OffsetDateTime atualizadoEm;

    @OneToMany(mappedBy = "unidadeNegocio", fetch = FetchType.LAZY)
    private List<Equipe> equipes = new ArrayList<>();

    @OneToMany(mappedBy = "unidadeNegocio", fetch = FetchType.LAZY)
    private List<Projeto> projetos = new ArrayList<>();

    public UnidadeNegocio() {
    }

    public UnidadeNegocio(UUID id, String codigo, String nome, String cidadeUf, String centroCustoPadrao,
                          String descricao, Boolean ativo, OffsetDateTime criadoEm, OffsetDateTime atualizadoEm) {
        this.id = id;
        this.codigo = codigo;
        this.nome = nome;
        this.cidadeUf = cidadeUf;
        this.centroCustoPadrao = centroCustoPadrao;
        this.descricao = descricao;
        this.ativo = ativo != null ? ativo : true;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCidadeUf() { return cidadeUf; }
    public void setCidadeUf(String cidadeUf) { this.cidadeUf = cidadeUf; }
    public String getCentroCustoPadrao() { return centroCustoPadrao; }
    public void setCentroCustoPadrao(String centroCustoPadrao) { this.centroCustoPadrao = centroCustoPadrao; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }
    public OffsetDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(OffsetDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    public List<Equipe> getEquipes() { return equipes; }
    public void setEquipes(List<Equipe> equipes) { this.equipes = equipes; }
    public List<Projeto> getProjetos() { return projetos; }
    public void setProjetos(List<Projeto> projetos) { this.projetos = projetos; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UnidadeNegocio that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}