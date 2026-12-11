package com.novacode.gmud.repository;

import com.novacode.gmud.model.Cliente;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ClienteRepository
        extends JpaRepository<Cliente, UUID>,
                JpaSpecificationExecutor<Cliente> {
}