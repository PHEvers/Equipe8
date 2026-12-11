package com.novacode.gmud.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "contrato", uniqueConstraints = {
        @UniqueConstraint(name = "uk_contrato_codigo", columnNames = {"codigo"})
})
public class Contrato {

    public enum ModeloCobranca {
        TIME_MATERIAL, FIXED_PRICE, DEDICATED_TEAM
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "codigo", nullable = false, length = 50)
    private String codigo;

    @Column(name = "nome", nullable = false, length = 200)
    private String nome;

    @Column(name = "centro_custo", length = 50)
    private String centroCusto;

    @Enumerated(EnumType.STRING)
    @Column(name = "modelo_cobranca", nullable = false, length = 30)
    private ModeloCobranca modeloCobranca;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    @Column(name = "horas_contratadas", precision = 12, scale = 2)
    private BigDecimal horasContratadas;

    @Column(name = "valor_hora", precision = 12, scale = 2)
    private BigDecimal valorHora;

    @Column(name = "valor_total_orcado", precision = 14, scale = 2)
    private BigDecimal valorTotalOrcado;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "moeda", nullable = false, length = 3, columnDefinition = "char(3)")
    private String moeda = "BRL";

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    public Contrato() {
    }

    public Contrato(UUID id, Cliente cliente, String codigo, String nome, String centroCusto,
                    ModeloCobranca modeloCobranca, LocalDate dataInicio, LocalDate dataFim,
                    BigDecimal horasContratadas, BigDecimal valorHora, BigDecimal valorTotalOrcado,
                    String moeda, Boolean ativo, OffsetDateTime criadoEm) {
        this.id = id;
        this.cliente = cliente;
        this.codigo = codigo;
        this.nome = nome;
        this.centroCusto = centroCusto;
        this.modeloCobranca = modeloCobranca;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.horasContratadas = horasContratadas;
        this.valorHora = valorHora;
        this.valorTotalOrcado = valorTotalOrcado;
        this.moeda = moeda != null ? moeda : "BRL";
        this.ativo = ativo != null ? ativo : true;
        this.criadoEm = criadoEm;
    }

    @PrePersist
    protected void onCreate() {
        if (this.moeda == null || this.moeda.isBlank()) {
            this.moeda = "BRL";
        }
        if (this.ativo == null) {
            this.ativo = true;
        }
        if (this.criadoEm == null) {
            this.criadoEm = OffsetDateTime.now();
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCentroCusto() { return centroCusto; }
    public void setCentroCusto(String centroCusto) { this.centroCusto = centroCusto; }
    public ModeloCobranca getModeloCobranca() { return modeloCobranca; }
    public void setModeloCobranca(ModeloCobranca modeloCobranca) { this.modeloCobranca = modeloCobranca; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public BigDecimal getHorasContratadas() { return horasContratadas; }
    public void setHorasContratadas(BigDecimal horasContratadas) { this.horasContratadas = horasContratadas; }
    public BigDecimal getValorHora() { return valorHora; }
    public void setValorHora(BigDecimal valorHora) { this.valorHora = valorHora; }
    public BigDecimal getValorTotalOrcado() { return valorTotalOrcado; }
    public void setValorTotalOrcado(BigDecimal valorTotalOrcado) { this.valorTotalOrcado = valorTotalOrcado; }
    public String getMoeda() { return moeda; }
    public void setMoeda(String moeda) { this.moeda = moeda; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Contrato contrato)) return false;
        return Objects.equals(id, contrato.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}