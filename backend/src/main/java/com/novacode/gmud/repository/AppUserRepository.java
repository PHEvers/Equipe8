package com.novacode.gmud.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.novacode.gmud.model.AppUser;

public interface AppUserRepository
        extends JpaRepository<AppUser, UUID>,
                JpaSpecificationExecutor<AppUser> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndUnidadesNegocio_UnidadeNegocio_IdAndUnidadesNegocio_UnidadeNegocio_AtivoTrue(
            String username,
            UUID unidadeNegocioId
    );
}