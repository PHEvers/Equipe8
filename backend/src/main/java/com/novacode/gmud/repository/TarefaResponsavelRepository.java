package com.novacode.gmud.repository;

import com.novacode.gmud.model.TarefaResponsavel;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TarefaResponsavelRepository
        extends JpaRepository<TarefaResponsavel, UUID>,
                JpaSpecificationExecutor<TarefaResponsavel> {
}