package com.novacode.gmud.repository;

import com.novacode.gmud.model.Sincronizacao;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SincronizacaoRepository
        extends JpaRepository<Sincronizacao, UUID>,
                JpaSpecificationExecutor<Sincronizacao> {
}