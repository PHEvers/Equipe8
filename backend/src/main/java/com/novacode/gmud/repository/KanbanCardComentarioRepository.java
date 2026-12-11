package com.novacode.gmud.repository;

import com.novacode.gmud.model.KanbanCardComentario;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KanbanCardComentarioRepository
        extends JpaRepository<KanbanCardComentario, UUID>,
                JpaSpecificationExecutor<KanbanCardComentario> {
}