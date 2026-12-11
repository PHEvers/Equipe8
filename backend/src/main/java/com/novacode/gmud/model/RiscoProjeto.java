package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "risco_projeto")
public class RiscoProjeto {

    public enum SeveridadeRisco {
        BAIXA, MEDIA, ALTA, CRITICA
    }

    public enum StatusRisco {
        ABERTO, MITIGANDO, RESOLVIDO, ACEITO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projeto_id", nullable = false)
    private Projeto projeto;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "impacto", nullable = false, columnDefinition = "TEXT")
    private String impacto;

    @Column(name = "causa_raiz", nullable = false, length = 50)
    private String causaRaiz;

    @Column(name = "descricao_causa", columnDefinition = "TEXT")
    private String descricaoCausa;

    @Column(name = "acao_sugerida", nullable = false, columnDefinition = "TEXT")
    private String acaoSugerida;

    @Enumerated(EnumType.STRING)
    @Column(name = "severidade", nullable = false, length = 20)
    private SeveridadeRisco severidade = SeveridadeRisco.MEDIA;

    @Column(name = "dias_parado", nullable = false)
    private Integer diasParado = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusRisco status = StatusRisco.ABERTO;

    @Column(name = "identificado_em", nullable = false)
    private OffsetDateTime identificadoEm;

    @Column(name = "resolvido_em")
    private OffsetDateTime resolvidoEm;

    public RiscoProjeto() {
    }

    public RiscoProjeto(UUID id, Projeto projeto, String titulo, String impacto, String causaRaiz,
                        String descricaoCausa, String acaoSugerida, SeveridadeRisco severidade,
                        Integer diasParado, StatusRisco status, OffsetDateTime identificadoEm,
                        OffsetDateTime resolvidoEm) {
        this.id = id;
        this.projeto = projeto;
        this.titulo = titulo;
        this.impacto = impacto;
        this.causaRaiz = causaRaiz;
        this.descricaoCausa = descricaoCausa;
        this.acaoSugerida = acaoSugerida;
        this.severidade = severidade != null ? severidade : SeveridadeRisco.MEDIA;
        this.diasParado = diasParado != null ? diasParado : 0;
        this.status = status != null ? status : StatusRisco.ABERTO;
        this.identificadoEm = identificadoEm;
        this.resolvidoEm = resolvidoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getImpacto() { return impacto; }
    public void setImpacto(String impacto) { this.impacto = impacto; }
    public String getCausaRaiz() { return causaRaiz; }
    public void setCausaRaiz(String causaRaiz) { this.causaRaiz = causaRaiz; }
    public String getDescricaoCausa() { return descricaoCausa; }
    public void setDescricaoCausa(String descricaoCausa) { this.descricaoCausa = descricaoCausa; }
    public String getAcaoSugerida() { return acaoSugerida; }
    public void setAcaoSugerida(String acaoSugerida) { this.acaoSugerida = acaoSugerida; }
    public SeveridadeRisco getSeveridade() { return severidade; }
    public void setSeveridade(SeveridadeRisco severidade) { this.severidade = severidade; }
    public Integer getDiasParado() { return diasParado; }
    public void setDiasParado(Integer diasParado) { this.diasParado = diasParado; }
    public StatusRisco getStatus() { return status; }
    public void setStatus(StatusRisco status) { this.status = status; }
    public OffsetDateTime getIdentificadoEm() { return identificadoEm; }
    public void setIdentificadoEm(OffsetDateTime identificadoEm) { this.identificadoEm = identificadoEm; }
    public OffsetDateTime getResolvidoEm() { return resolvidoEm; }
    public void setResolvidoEm(OffsetDateTime resolvidoEm) { this.resolvidoEm = resolvidoEm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RiscoProjeto that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}