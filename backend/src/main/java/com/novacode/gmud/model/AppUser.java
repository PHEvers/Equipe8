package com.novacode.gmud.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "app_user", uniqueConstraints = {
        @UniqueConstraint(name = "uk_app_user_username", columnNames = {"username"}),
        @UniqueConstraint(name = "uk_app_user_email", columnNames = {"email"})
})
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "username", nullable = false, length = 255)
    private String username;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;

    @Column(name = "cargo_funcao", length = 120)
    private String cargoFuncao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gestor_id")
    private AppUser gestor;

    @OneToMany(mappedBy = "gestor", fetch = FetchType.LAZY)
    private List<AppUser> subordinados = new ArrayList<>();

    @Column(name = "capacidade_semanal_horas", nullable = false, precision = 5, scale = 2)
    private BigDecimal capacidadeSemanalHoras = new BigDecimal("40.00");

    @Column(name = "taxa_hora_padrao", precision = 12, scale = 2)
    private BigDecimal taxaHoraPadrao;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    @Column(name = "mfa_enabled", nullable = false)
    private Boolean mfaEnabled = false;

    @Column(name = "totp_secret_encrypted", length = 512)
    private String totpSecretEncrypted;

    @Column(name = "mfa_last_accepted_time_step")
    private Long mfaLastAcceptedTimeStep;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em")
    private OffsetDateTime atualizadoEm;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<UserRole> roles = new ArrayList<>();

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<UserUnidadeNegocio> unidadesNegocio = new ArrayList<>();

    public AppUser() {
    }

    public AppUser(UUID id, String username, String email, String password, String fullName, String cargoFuncao,
                   AppUser gestor, BigDecimal capacidadeSemanalHoras, BigDecimal taxaHoraPadrao, Boolean enabled,
                   Boolean mfaEnabled, String totpSecretEncrypted, Long mfaLastAcceptedTimeStep,
                   OffsetDateTime criadoEm, OffsetDateTime atualizadoEm) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.cargoFuncao = cargoFuncao;
        this.gestor = gestor;
        this.capacidadeSemanalHoras = capacidadeSemanalHoras != null ? capacidadeSemanalHoras : new BigDecimal("40.00");
        this.taxaHoraPadrao = taxaHoraPadrao;
        this.enabled = enabled != null ? enabled : true;
        this.mfaEnabled = mfaEnabled != null ? mfaEnabled : false;
        this.totpSecretEncrypted = totpSecretEncrypted;
        this.mfaLastAcceptedTimeStep = mfaLastAcceptedTimeStep;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getCargoFuncao() { return cargoFuncao; }
    public void setCargoFuncao(String cargoFuncao) { this.cargoFuncao = cargoFuncao; }
    public AppUser getGestor() { return gestor; }
    public void setGestor(AppUser gestor) { this.gestor = gestor; }
    public List<AppUser> getSubordinados() { return subordinados; }
    public void setSubordinados(List<AppUser> subordinados) { this.subordinados = subordinados; }
    public BigDecimal getCapacidadeSemanalHoras() { return capacidadeSemanalHoras; }
    public void setCapacidadeSemanalHoras(BigDecimal capacidadeSemanalHoras) { this.capacidadeSemanalHoras = capacidadeSemanalHoras; }
    public BigDecimal getTaxaHoraPadrao() { return taxaHoraPadrao; }
    public void setTaxaHoraPadrao(BigDecimal taxaHoraPadrao) { this.taxaHoraPadrao = taxaHoraPadrao; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public Boolean getMfaEnabled() { return mfaEnabled; }
    public void setMfaEnabled(Boolean mfaEnabled) { this.mfaEnabled = mfaEnabled; }
    public String getTotpSecretEncrypted() { return totpSecretEncrypted; }
    public void setTotpSecretEncrypted(String totpSecretEncrypted) { this.totpSecretEncrypted = totpSecretEncrypted; }
    public Long getMfaLastAcceptedTimeStep() { return mfaLastAcceptedTimeStep; }
    public void setMfaLastAcceptedTimeStep(Long mfaLastAcceptedTimeStep) { this.mfaLastAcceptedTimeStep = mfaLastAcceptedTimeStep; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(OffsetDateTime criadoEm) { this.criadoEm = criadoEm; }
    public OffsetDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(OffsetDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    public List<UserRole> getRoles() { return roles; }
    public void setRoles(List<UserRole> roles) { this.roles = roles; }
    public List<UserUnidadeNegocio> getUnidadesNegocio() { return unidadesNegocio; }
    public void setUnidadesNegocio(List<UserUnidadeNegocio> unidadesNegocio) { this.unidadesNegocio = unidadesNegocio; }
    public boolean isEnabled() { return enabled; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AppUser appUser)) return false;
        return Objects.equals(id, appUser.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}