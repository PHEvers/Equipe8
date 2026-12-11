package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "user_unidade_negocio")
public class UserUnidadeNegocio {

    @EmbeddedId
    private UserUnidadeNegocioId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("unidadeNegocioId")
    @JoinColumn(name = "unidade_negocio_id", nullable = false)
    private UnidadeNegocio unidadeNegocio;

    @Column(name = "gestor_unidade", nullable = false)
    private Boolean gestorUnidade = false;

    public UserUnidadeNegocio() {
    }

    public UserUnidadeNegocio(AppUser user, UnidadeNegocio unidadeNegocio, Boolean gestorUnidade) {
        this.user = user;
        this.unidadeNegocio = unidadeNegocio;
        this.gestorUnidade = gestorUnidade != null ? gestorUnidade : false;
        this.id = new UserUnidadeNegocioId(
                user != null ? user.getId() : null,
                unidadeNegocio != null ? unidadeNegocio.getId() : null
        );
    }

    public UserUnidadeNegocioId getId() { return id; }
    public void setId(UserUnidadeNegocioId id) { this.id = id; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public UnidadeNegocio getUnidadeNegocio() { return unidadeNegocio; }
    public void setUnidadeNegocio(UnidadeNegocio unidadeNegocio) { this.unidadeNegocio = unidadeNegocio; }
    public Boolean getGestorUnidade() { return gestorUnidade; }
    public void setGestorUnidade(Boolean gestorUnidade) { this.gestorUnidade = gestorUnidade; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserUnidadeNegocio that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Embeddable
    public static class UserUnidadeNegocioId implements Serializable {

		private static final long serialVersionUID = 1L;

		@Column(name = "user_id", nullable = false)
        private UUID userId;

        @Column(name = "unidade_negocio_id", nullable = false)
        private UUID unidadeNegocioId;

        public UserUnidadeNegocioId() {
        }

        public UserUnidadeNegocioId(UUID userId, UUID unidadeNegocioId) {
            this.userId = userId;
            this.unidadeNegocioId = unidadeNegocioId;
        }

        public UUID getUserId() { return userId; }
        public void setUserId(UUID userId) { this.userId = userId; }
        public UUID getUnidadeNegocioId() { return unidadeNegocioId; }
        public void setUnidadeNegocioId(UUID unidadeNegocioId) { this.unidadeNegocioId = unidadeNegocioId; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof UserUnidadeNegocioId that)) return false;
            return Objects.equals(userId, that.userId) && Objects.equals(unidadeNegocioId, that.unidadeNegocioId);
        }

        @Override
        public int hashCode() { return Objects.hash(userId, unidadeNegocioId); }
    }
}