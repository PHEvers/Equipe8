package com.novacode.gmud.repository;

import com.novacode.gmud.model.UserRole;
import com.novacode.gmud.model.UserRole.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserRoleRepository
        extends JpaRepository<UserRole, UserRoleId>,
                JpaSpecificationExecutor<UserRole> {
}