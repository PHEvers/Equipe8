package com.novacode.gmud.repository;

import com.novacode.gmud.model.KanbanBoard;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KanbanBoardRepository
        extends JpaRepository<KanbanBoard, UUID>,
                JpaSpecificationExecutor<KanbanBoard> {
}