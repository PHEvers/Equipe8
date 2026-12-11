package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "sincronizacao")
public class Sincronizacao {

    public enum StatusSincronizacao {
        PENDENTE, EM_ANDAMENTO, CONCLUIDA, ERRO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "integracao_id", nullable = false)
    private Integracao integracao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusSincronizacao status = StatusSincronizacao.PENDENTE;

    @Column(name = "registros_consultados", nullable = false)
    private Integer registrosConsultados = 0;

    @Column(name = "registros_importados", nullable = false)
    private Integer registrosImportados = 0;

    @Column(name = "registros_atualizados", nullable = false)
    private Integer registrosAtualizados = 0;

    @Column(name = "registros_com_erro", nullable = false)
    private Integer registrosComErro = 0;

    @Column(name = "inicio")
    private OffsetDateTime inicio;

    @Column(name = "fim")
    private OffsetDateTime fim;

    @Column(name = "detalhes_erro", columnDefinition = "TEXT")
    private String detalhesErro;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    public Sincronizacao() {
    }

    public Sincronizacao(UUID id, Integracao integracao, StatusSincronizacao status, Integer registrosConsultados,
                         Integer registrosImportados, Integer registrosAtualizados, Integer registrosComErro,
                         OffsetDateTime inicio, OffsetDateTime fim, String detalhesErro, OffsetDateTime criadoEm) {
        this.id = id;
        this.integracao = integracao;
        this.status = status != null ? status : StatusSincronizacao.PENDENTE;
        this.registrosConsultados = registrosConsultados != null ? registrosConsultados : 0;
        this.registrosImportados = registrosImportados != null ? registrosImportados : 0;
        this.registrosAtualizados = registrosAtualizados != null ? registrosAtualizados : 0;
        this.registrosComErro = registrosComErro != null ? registrosComErro : 0;
        this.inicio = inicio;
        this.fim = fim;
        this.detalhesErro = detalhesErro;
        this.criadoEm = criadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Integracao getIntegracao() { return integracao; }
    public void setIntegracao(Integracao integracao) { this.integracao = integracao; }
    public StatusSincronizacao getStatus() { return status; }
    public void setStatus(StatusSincronizacao status) { this.status = status; }
    public Integer getRegistrosConsultados() { return registrosConsultados; }
    public void setRegistrosConsultados(Integer registrosConsultados) { this.registrosConsultados = registrosConsultados; }
    public Integer getRegistrosImportados() { return registrosImportados; }
    public void setRegistrosImportados(Integer registrosImportados) { this.registrosImportados = registrosImportados; }
    public Integer getRegistrosAtualizados() { return registrosAtualizados; }
    public void setRegistrosAtualizados(Integer registrosAtualizados) { this.registrosAtualizados = registrosAtualizados; }
    public Integer getRegistrosComErro() { return registrosComErro; }
    public void setRegistrosComErro(Integer registrosComErro) { this.registrosComErro = registrosComErro; }
    public OffsetDateTime getInicio() { return inicio; }
    public void setInicio(OffsetDateTime inicio) { this.inicio = inicio; }
    public OffsetDateTime getFim() { return fim; }
    public void setFim(OffsetDateTime fim) { this.fim = fim; }
    public String getDetalhesErro() { return detalhesErro; }
    public void setDetalhesErro(String detalhesErro) { this.detalhesErro = detalhesErro; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sincronizacao that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}