package com.novacode.gmud.repository;

import com.novacode.gmud.model.AlocacaoProfissional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AlocacaoProfissionalRepository
        extends JpaRepository<AlocacaoProfissional, UUID>,
                JpaSpecificationExecutor<AlocacaoProfissional> {
}