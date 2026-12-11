package com.novacode.gmud.repository;

import com.novacode.gmud.model.Sprint;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SprintRepository
        extends JpaRepository<Sprint, UUID>,
                JpaSpecificationExecutor<Sprint> {
}