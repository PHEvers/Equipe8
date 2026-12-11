package com.novacode.gmud.repository;

import com.novacode.gmud.model.UserUnidadeNegocio;
import com.novacode.gmud.model.UserUnidadeNegocio.UserUnidadeNegocioId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserUnidadeNegocioRepository
        extends JpaRepository<UserUnidadeNegocio, UserUnidadeNegocioId>,
                JpaSpecificationExecutor<UserUnidadeNegocio> {
}