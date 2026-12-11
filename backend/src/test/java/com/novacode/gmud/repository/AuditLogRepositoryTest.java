package com.novacode.gmud.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.novacode.gmud.model.AuditLog;

@GmudDataJpaTest
class AuditLogRepositoryTest {

    @Autowired
    private AuditLogRepository repository;

    @Test
    @DisplayName("Deve persistir e consultar AuditLog com preenchimento automático de createdAt")
    void devePersistirEConsultarAuditLog() {
        // Arrange
        AuditLog log = new AuditLog();
        log.setActorUserId(UUID.randomUUID());
        log.setActorUsername("ana.silva");
        log.setAction("POST /api/v1/projetos");
        log.setHttpMethod("POST");
        log.setRequestPath("/api/v1/projetos");
        log.setResponseStatus(201);
        log.setIpAddress("127.0.0.1");
        log.setSuccess(true);

        // Stub

        // Act
        AuditLog saved = repository.saveAndFlush(log);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(AuditLog::getActorUsername, AuditLog::getResponseStatus, AuditLog::getIpAddress)
                .containsExactly("ana.silva", 201, "127.0.0.1");
    }

    @Test
    @DisplayName("Deve filtrar por Specification e paginar registros de auditoria")
    void deveFiltrarEPaginarAuditLogs() {
        // Arrange
        AuditLog log1 = new AuditLog();
        log1.setActorUsername("bruno");
        log1.setAction("CREATE");
        log1.setSuccess(true);
        repository.save(log1);

        AuditLog log2 = new AuditLog();
        log2.setActorUsername("carla");
        log2.setAction("DELETE");
        log2.setSuccess(false);
        repository.saveAndFlush(log2);

        Specification<AuditLog> apenasFalhas = (root, query, cb) -> cb.isFalse(root.get("success"));

        // Stub

        // Act
        var page = repository.findAll(apenasFalhas, PageRequest.of(0, 10, Sort.by("actorUsername").ascending()));

        // Assert
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent()).extracting(AuditLog::getActorUsername).containsExactly("carla");
    }

    @Test
    @DisplayName("Deve rejeitar AuditLog sem campos obrigatórios")
    void deveRejeitarAuditLogSemCamposObrigatorios() {
        // Arrange
        AuditLog invalid = new AuditLog();
        invalid.setAction("GET");

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalid))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
