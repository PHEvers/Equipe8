package com.novacode.gmud.repository;

import com.novacode.gmud.model.KanbanCardLabelRel;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KanbanCardLabelRelRepository
        extends JpaRepository<KanbanCardLabelRel, UUID>,
                JpaSpecificationExecutor<KanbanCardLabelRel> {
}