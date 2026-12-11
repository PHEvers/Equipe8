package com.novacode.gmud.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.novacode.gmud.model.Role;

public interface RoleRepository
        extends JpaRepository<Role, UUID>,
                JpaSpecificationExecutor<Role> {

    Optional<Role> findByRoleName(String roleName);

    List<Role> findAllByIdInAndEnabledTrue(Set<UUID> ids);
}