package com.novacode.gmud.repository;

import com.novacode.gmud.model.TimerPausa;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TimerPausaRepository
        extends JpaRepository<TimerPausa, UUID>,
                JpaSpecificationExecutor<TimerPausa> {
}