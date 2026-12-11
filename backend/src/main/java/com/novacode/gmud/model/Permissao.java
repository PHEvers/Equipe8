package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "permissao", uniqueConstraints = {
        @UniqueConstraint(name = "uk_permissao_codigo", columnNames = {"codigo"})
})
public class Permissao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "codigo", nullable = false, length = 100)
    private String codigo;

    @Column(name = "descricao", length = 255)
    private String descricao;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    public Permissao() {
    }

    public Permissao(UUID id, String codigo, String descricao, Boolean enabled) {
        this.id = id;
        this.codigo = codigo;
        this.descricao = descricao;
        this.enabled = enabled != null ? enabled : true;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Permissao permissao)) return false;
        return Objects.equals(id, permissao.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}