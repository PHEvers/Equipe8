package com.novacode.gmud.repository;

import com.novacode.gmud.model.DecisaoExecutiva;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DecisaoExecutivaRepository
        extends JpaRepository<DecisaoExecutiva, UUID>,
                JpaSpecificationExecutor<DecisaoExecutiva> {
}