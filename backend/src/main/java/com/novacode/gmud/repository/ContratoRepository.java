package com.novacode.gmud.repository;

import com.novacode.gmud.model.Contrato;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ContratoRepository
        extends JpaRepository<Contrato, UUID>,
                JpaSpecificationExecutor<Contrato> {
}