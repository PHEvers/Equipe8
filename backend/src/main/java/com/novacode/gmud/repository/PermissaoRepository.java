package com.novacode.gmud.repository;

import com.novacode.gmud.model.Permissao;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PermissaoRepository
        extends JpaRepository<Permissao, UUID>,
                JpaSpecificationExecutor<Permissao> {
}