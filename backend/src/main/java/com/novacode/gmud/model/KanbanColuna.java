package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "kanban_coluna", uniqueConstraints = {
        @UniqueConstraint(name = "uk_kanban_coluna_posicao", columnNames = {"board_id", "posicao"}),
        @UniqueConstraint(name = "uk_kanban_coluna_id_board", columnNames = {"id", "board_id"})
})
public class KanbanColuna {

    public enum CategoriaColuna {
        BACKLOG, TODO, IN_PROGRESS, REVIEW, TESTING, BLOCKED, DONE, CANCELLED
    }

    public enum TipoColuna {
        ENTRADA, TRABALHO, SAIDA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "board_id", nullable = false)
    private KanbanBoard board;

    @Column(name = "codigo", length = 50)
    private String codigo;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", nullable = false, length = 30)
    private CategoriaColuna categoria;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_coluna", nullable = false, length = 20)
    private TipoColuna tipoColuna = TipoColuna.TRABALHO;

    @Column(name = "posicao", nullable = false)
    private Integer posicao;

    @Column(name = "limite_wip")
    private Integer limiteWip;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "cor", length = 20)
    private String cor;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    public KanbanColuna() {
    }

    public KanbanColuna(UUID id, KanbanBoard board, String codigo, String nome, CategoriaColuna categoria,
                        TipoColuna tipoColuna, Integer posicao, Integer limiteWip, String descricao,
                        String cor, Boolean ativo, OffsetDateTime criadoEm) {
        this.id = id;
        this.board = board;
        this.codigo = codigo;
        this.nome = nome;
        this.categoria = categoria;
        this.tipoColuna = tipoColuna != null ? tipoColuna : TipoColuna.TRABALHO;
        this.posicao = posicao;
        this.limiteWip = limiteWip;
        this.descricao = descricao;
        this.cor = cor;
        this.ativo = ativo != null ? ativo : true;
        this.criadoEm = criadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public KanbanBoard getBoard() { return board; }
    public void setBoard(KanbanBoard board) { this.board = board; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public CategoriaColuna getCategoria() { return categoria; }
    public void setCategoria(CategoriaColuna categoria) { this.categoria = categoria; }
    public TipoColuna getTipoColuna() { return tipoColuna; }
    public void setTipoColuna(TipoColuna tipoColuna) { this.tipoColuna = tipoColuna; }
    public Integer getPosicao() { return posicao; }
    public void setPosicao(Integer posicao) { this.posicao = posicao; }
    public Integer getLimiteWip() { return limiteWip; }
    public void setLimiteWip(Integer limiteWip) { this.limiteWip = limiteWip; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KanbanColuna that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}