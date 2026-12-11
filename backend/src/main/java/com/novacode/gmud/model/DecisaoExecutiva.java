package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "decisao_executiva")
public class DecisaoExecutiva {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidade_negocio_id")
    private UnidadeNegocio unidadeNegocio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_id")
    private Projeto projeto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sobreposicao_id")
    private SobreposicaoEscopo sobreposicao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "risco_id")
    private RiscoProjeto risco;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "decidido_por", nullable = false)
    private AppUser decididoPor;

    @Column(name = "tipo_decisao", nullable = false, length = 40)
    private String tipoDecisao;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "justificativa", columnDefinition = "TEXT")
    private String justificativa;

    @Column(name = "unidades_notificadas", nullable = false)
    private Boolean unidadesNotificadas = false;

    @Column(name = "decidido_em", nullable = false)
    private OffsetDateTime decididoEm;

    public DecisaoExecutiva() {
    }

    public DecisaoExecutiva(UUID id, UnidadeNegocio unidadeNegocio, Projeto projeto, SobreposicaoEscopo sobreposicao,
                            RiscoProjeto risco, AppUser decididoPor, String tipoDecisao, String titulo,
                            String justificativa, Boolean unidadesNotificadas, OffsetDateTime decididoEm) {
        this.id = id;
        this.unidadeNegocio = unidadeNegocio;
        this.projeto = projeto;
        this.sobreposicao = sobreposicao;
        this.risco = risco;
        this.decididoPor = decididoPor;
        this.tipoDecisao = tipoDecisao;
        this.titulo = titulo;
        this.justificativa = justificativa;
        this.unidadesNotificadas = unidadesNotificadas != null ? unidadesNotificadas : false;
        this.decididoEm = decididoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UnidadeNegocio getUnidadeNegocio() { return unidadeNegocio; }
    public void setUnidadeNegocio(UnidadeNegocio unidadeNegocio) { this.unidadeNegocio = unidadeNegocio; }
    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }
    public SobreposicaoEscopo getSobreposicao() { return sobreposicao; }
    public void setSobreposicao(SobreposicaoEscopo sobreposicao) { this.sobreposicao = sobreposicao; }
    public RiscoProjeto getRisco() { return risco; }
    public void setRisco(RiscoProjeto risco) { this.risco = risco; }
    public AppUser getDecididoPor() { return decididoPor; }
    public void setDecididoPor(AppUser decididoPor) { this.decididoPor = decididoPor; }
    public String getTipoDecisao() { return tipoDecisao; }
    public void setTipoDecisao(String tipoDecisao) { this.tipoDecisao = tipoDecisao; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }
    public Boolean getUnidadesNotificadas() { return unidadesNotificadas; }
    public void setUnidadesNotificadas(Boolean unidadesNotificadas) { this.unidadesNotificadas = unidadesNotificadas; }
    public OffsetDateTime getDecididoEm() { return decididoEm; }
    public void setDecididoEm(OffsetDateTime decididoEm) { this.decididoEm = decididoEm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DecisaoExecutiva that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}