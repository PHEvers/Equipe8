package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "registro_externo", uniqueConstraints = {
        @UniqueConstraint(name = "uk_registro_externo", columnNames = {"integracao_id", "tipo_registro", "identificador_externo"})
})
public class RegistroExterno {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "integracao_id", nullable = false)
    private Integracao integracao;

    @Column(name = "tipo_registro", nullable = false, length = 50)
    private String tipoRegistro;

    @Column(name = "identificador_externo", nullable = false, length = 150)
    private String identificadorExterno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tarefa_id")
    private Tarefa tarefa;

    @Column(name = "dados_originais", nullable = false, columnDefinition = "jsonb")
    private String dadosOriginais;

    @Column(name = "sincronizado_em", nullable = false)
    private OffsetDateTime sincronizadoEm;

    public RegistroExterno() {
    }

    public RegistroExterno(UUID id, Integracao integracao, String tipoRegistro, String identificadorExterno,
                           Tarefa tarefa, String dadosOriginais, OffsetDateTime sincronizadoEm) {
        this.id = id;
        this.integracao = integracao;
        this.tipoRegistro = tipoRegistro;
        this.identificadorExterno = identificadorExterno;
        this.tarefa = tarefa;
        this.dadosOriginais = dadosOriginais;
        this.sincronizadoEm = sincronizadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Integracao getIntegracao() { return integracao; }
    public void setIntegracao(Integracao integracao) { this.integracao = integracao; }
    public String getTipoRegistro() { return tipoRegistro; }
    public void setTipoRegistro(String tipoRegistro) { this.tipoRegistro = tipoRegistro; }
    public String getIdentificadorExterno() { return identificadorExterno; }
    public void setIdentificadorExterno(String identificadorExterno) { this.identificadorExterno = identificadorExterno; }
    public Tarefa getTarefa() { return tarefa; }
    public void setTarefa(Tarefa tarefa) { this.tarefa = tarefa; }
    public String getDadosOriginais() { return dadosOriginais; }
    public void setDadosOriginais(String dadosOriginais) { this.dadosOriginais = dadosOriginais; }
    public OffsetDateTime getSincronizadoEm() { return sincronizadoEm; }
    public void setSincronizadoEm(OffsetDateTime sincronizadoEm) { this.sincronizadoEm = sincronizadoEm; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RegistroExterno that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}