package com.novacode.gmud.repository;

import com.novacode.gmud.model.SobreposicaoEscopo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SobreposicaoEscopoRepository
        extends JpaRepository<SobreposicaoEscopo, UUID>,
                JpaSpecificationExecutor<SobreposicaoEscopo> {
}