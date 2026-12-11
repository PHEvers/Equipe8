package com.novacode.gmud.repository;

import com.novacode.gmud.model.Tarefa;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TarefaRepository
        extends JpaRepository<Tarefa, UUID>,
                JpaSpecificationExecutor<Tarefa> {
}