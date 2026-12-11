package com.novacode.gmud.repository;

import com.novacode.gmud.model.KanbanColuna;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KanbanColunaRepository
        extends JpaRepository<KanbanColuna, UUID>,
                JpaSpecificationExecutor<KanbanColuna> {
}