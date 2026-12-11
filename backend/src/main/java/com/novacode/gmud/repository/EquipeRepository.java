package com.novacode.gmud.repository;

import com.novacode.gmud.model.Equipe;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EquipeRepository
        extends JpaRepository<Equipe, UUID>,
                JpaSpecificationExecutor<Equipe> {
}