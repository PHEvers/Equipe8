package com.novacode.gmud.repository;

import com.novacode.gmud.model.Projeto;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProjetoRepository
        extends JpaRepository<Projeto, UUID>,
                JpaSpecificationExecutor<Projeto> {
}