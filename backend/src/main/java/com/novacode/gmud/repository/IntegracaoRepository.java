package com.novacode.gmud.repository;

import com.novacode.gmud.model.Integracao;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface IntegracaoRepository
        extends JpaRepository<Integracao, UUID>,
                JpaSpecificationExecutor<Integracao> {
}