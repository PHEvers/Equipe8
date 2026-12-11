package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "sobreposicao_escopo")
public class SobreposicaoEscopo {

    public enum StatusSobreposicao {
        DETECTADA, EM_ANALISE, CONSOLIDADA, DESCARTADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projeto_origem_id", nullable = false)
    private Projeto projetoOrigem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projeto_destino_id", nullable = false)
    private Projeto projetoDestino;

    @Column(name = "similaridade_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal similaridadePct;

    @Column(name = "entregaveis_compartilhados", nullable = false)
    private Integer entregaveisCompartilhados = 0;

    @Column(name = "horas_economizadas_estimadas", precision = 10, scale = 2)
    private BigDecimal horasEconomizadasEstimadas;

    @Column(name = "analise_ia", nullable = false, columnDefinition = "TEXT")
    private String analiseIa;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusSobreposicao status = StatusSobreposicao.DETECTADA;

    @Column(name = "detectado_em", nullable = false)
    private OffsetDateTime detectadoEm;

    public SobreposicaoEscopo() {
    }

    public SobreposicaoEscopo(UUID id, Projeto projetoOrigem, Projeto projetoDestino, BigDecimal similaridadePct,
                              Integer entregaveisCompartilhados, BigDecimal horasEconomizadasEstimadas,
                              String analiseIa, StatusSobreposicao status, OffsetDateTime detectadoEm) {
        this.id = id;
        this.projetoOrigem = projetoOrigem;
        this.projetoDestino = projetoDestino;
        this.similaridadePct = similaridadePct;
        this.entregaveisCompartilhados = entregaveisCompartilhados != null ? entregaveisCompartilhados : 0;
        this.horasEconomizadasEstimadas = horasEconomizadasEstimadas;
        this.analiseIa = analiseIa;
        this.status = status != null ? status : StatusSobreposicao.DETECTADA;
        this.detectadoEm = detectadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Projeto getProjetoOrigem() { return projetoOrigem; }
    public void setProjetoOrigem(Projeto projetoOrigem) { this.projetoOrigem = projetoOrigem; }
    public Projeto getProjetoDestino() { return projetoDestino; }
    public void setProjetoDestino(Projeto projetoDestino) { this.projetoDestino = projetoDestino; }
    public BigDecimal getSimilaridadePct() { return similaridadePct; }
    public void setSimilaridadePct(BigDecimal similaridadePct) { this.similaridadePct = similaridadePct; }
    public Integer getEntregaveisCompartilhados() { return entregaveisCompartilhados; }
    public void setEntregaveisCompartilhados(Integer entregaveisCompartilhados) { this.entregaveisCompartilhados = entregaveisCompartilhados; }
    public BigDecimal getHorasEconomizadasEstimadas() { return horasEconomizadasEstimadas; }
    public void setHorasEconomizadasEstimadas(BigDecimal horasEconomizadasEstimadas) { this.horasEconomizadasEstimadas = horasEconomizadasEstimadas; }
    public String getAnaliseIa() { return analiseIa; }
    public void setAnaliseIa(String analiseIa) { this.analiseIa = analiseIa; }
    public StatusSobreposicao getStatus() { return status; }
    public void setStatus(StatusSobreposicao status) { this.status = status; }
    public OffsetDateTime getDetectadoEm() { return detectadoEm; }
    public void setDetectadoEm(OffsetDateTime detectadoEm) { this.detectadoEm = detectadoEm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SobreposicaoEscopo that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}