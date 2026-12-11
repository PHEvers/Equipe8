package com.novacode.gmud.repository;

import com.novacode.gmud.model.RolePermissao;
import com.novacode.gmud.model.RolePermissao.RolePermissaoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RolePermissaoRepository
        extends JpaRepository<RolePermissao, RolePermissaoId>,
                JpaSpecificationExecutor<RolePermissao> {
}