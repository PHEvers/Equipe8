package com.novacode.gmud.repository;

import com.novacode.gmud.model.TimesheetItem;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TimesheetItemRepository
        extends JpaRepository<TimesheetItem, UUID>,
                JpaSpecificationExecutor<TimesheetItem> {
}