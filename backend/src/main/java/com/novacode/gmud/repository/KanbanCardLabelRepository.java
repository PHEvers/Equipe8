package com.novacode.gmud.repository;

import com.novacode.gmud.model.KanbanCardLabel;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KanbanCardLabelRepository
        extends JpaRepository<KanbanCardLabel, UUID>,
                JpaSpecificationExecutor<KanbanCardLabel> {
}