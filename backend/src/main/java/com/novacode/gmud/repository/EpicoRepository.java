package com.novacode.gmud.repository;

import com.novacode.gmud.model.Epico;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EpicoRepository
        extends JpaRepository<Epico, UUID>,
                JpaSpecificationExecutor<Epico> {
}