package com.novacode.gmud.repository;

import com.novacode.gmud.model.Anexo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AnexoRepository
        extends JpaRepository<Anexo, UUID>,
                JpaSpecificationExecutor<Anexo> {
}