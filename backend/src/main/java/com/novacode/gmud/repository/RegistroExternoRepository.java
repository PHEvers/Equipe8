package com.novacode.gmud.repository;

import com.novacode.gmud.model.RegistroExterno;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RegistroExternoRepository
        extends JpaRepository<RegistroExterno, UUID>,
                JpaSpecificationExecutor<RegistroExterno> {
}