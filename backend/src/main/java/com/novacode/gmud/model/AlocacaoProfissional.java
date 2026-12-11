package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "alocacao_profissional")
public class AlocacaoProfissional {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contrato_id", nullable = false)
    private Contrato contrato;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_id")
    private Projeto projeto;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    @Column(name = "percentual_alocacao", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualAlocacao = new BigDecimal("100.00");

    @Column(name = "horas_semanais", nullable = false, precision = 5, scale = 2)
    private BigDecimal horasSemanais = new BigDecimal("40.00");

    @Column(name = "valor_hora", precision = 12, scale = 2)
    private BigDecimal valorHora;

    @Column(name = "faturavel", nullable = false)
    private Boolean faturavel = true;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    public AlocacaoProfissional() {
    }

    public AlocacaoProfissional(UUID id, AppUser user, Contrato contrato, Projeto projeto, LocalDate dataInicio,
                                LocalDate dataFim, BigDecimal percentualAlocacao, BigDecimal horasSemanais,
                                BigDecimal valorHora, Boolean faturavel, Boolean ativo, OffsetDateTime criadoEm) {
        this.id = id;
        this.user = user;
        this.contrato = contrato;
        this.projeto = projeto;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.percentualAlocacao = percentualAlocacao != null ? percentualAlocacao : new BigDecimal("100.00");
        this.horasSemanais = horasSemanais != null ? horasSemanais : new BigDecimal("40.00");
        this.valorHora = valorHora;
        this.faturavel = faturavel != null ? faturavel : true;
        this.ativo = ativo != null ? ativo : true;
        this.criadoEm = criadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public Contrato getContrato() { return contrato; }
    public void setContrato(Contrato contrato) { this.contrato = contrato; }
    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public BigDecimal getPercentualAlocacao() { return percentualAlocacao; }
    public void setPercentualAlocacao(BigDecimal percentualAlocacao) { this.percentualAlocacao = percentualAlocacao; }
    public BigDecimal getHorasSemanais() { return horasSemanais; }
    public void setHorasSemanais(BigDecimal horasSemanais) { this.horasSemanais = horasSemanais; }
    public BigDecimal getValorHora() { return valorHora; }
    public void setValorHora(BigDecimal valorHora) { this.valorHora = valorHora; }
    public Boolean getFaturavel() { return faturavel; }
    public void setFaturavel(Boolean faturavel) { this.faturavel = faturavel; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AlocacaoProfissional that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}