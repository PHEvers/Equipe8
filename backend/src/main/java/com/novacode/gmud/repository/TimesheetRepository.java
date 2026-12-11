package com.novacode.gmud.repository;

import com.novacode.gmud.model.Timesheet;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TimesheetRepository
        extends JpaRepository<Timesheet, UUID>,
                JpaSpecificationExecutor<Timesheet> {
}