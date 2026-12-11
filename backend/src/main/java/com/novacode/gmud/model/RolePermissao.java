package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "role_permissao")
public class RolePermissao {

    @EmbeddedId
    private RolePermissaoId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("roleId")
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("permissaoId")
    @JoinColumn(name = "permissao_id", nullable = false)
    private Permissao permissao;

    public RolePermissao() {
    }

    public RolePermissao(Role role, Permissao permissao) {
        this.role = role;
        this.permissao = permissao;
        this.id = new RolePermissaoId(
                role != null ? role.getId() : null,
                permissao != null ? permissao.getId() : null
        );
    }

    public RolePermissaoId getId() { return id; }
    public void setId(RolePermissaoId id) { this.id = id; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Permissao getPermissao() { return permissao; }
    public void setPermissao(Permissao permissao) { this.permissao = permissao; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RolePermissao that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Embeddable
    public static class RolePermissaoId implements Serializable {

		private static final long serialVersionUID = 1L;

		@Column(name = "role_id", nullable = false)
        private UUID roleId;

        @Column(name = "permissao_id", nullable = false)
        private UUID permissaoId;

        public RolePermissaoId() {
        }

        public RolePermissaoId(UUID roleId, UUID permissaoId) {
            this.roleId = roleId;
            this.permissaoId = permissaoId;
        }

        public UUID getRoleId() { return roleId; }
        public void setRoleId(UUID roleId) { this.roleId = roleId; }
        public UUID getPermissaoId() { return permissaoId; }
        public void setPermissaoId(UUID permissaoId) { this.permissaoId = permissaoId; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof RolePermissaoId that)) return false;
            return Objects.equals(roleId, that.roleId) && Objects.equals(permissaoId, that.permissaoId);
        }

        @Override
        public int hashCode() { return Objects.hash(roleId, permissaoId); }
    }
}