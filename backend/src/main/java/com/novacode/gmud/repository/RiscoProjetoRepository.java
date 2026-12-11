package com.novacode.gmud.repository;

import com.novacode.gmud.model.RiscoProjeto;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RiscoProjetoRepository
        extends JpaRepository<RiscoProjeto, UUID>,
                JpaSpecificationExecutor<RiscoProjeto> {
}