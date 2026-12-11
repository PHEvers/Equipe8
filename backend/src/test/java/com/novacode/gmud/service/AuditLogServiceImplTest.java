package com.novacode.gmud.service;

import static com.novacode.gmud.service.ServiceTestSupport.executePredicateAndPage;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.novacode.gmud.model.AuditLog;
import com.novacode.gmud.repository.AuditLogRepository;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceImplTest {

    @Mock private AuditLogRepository repository;
    @InjectMocks private AuditLogServiceImpl service;

    @Test
    void devePersistirAuditoriaComOsDadosDaRequisicao() {
        // Arrange
        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);

        // Act
        service.record("usuario@exemplo.com", "POST", "/api/v1/tarefas", 201);

        // Assert
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getActorUsername()).isEqualTo("usuario@exemplo.com");
        assertThat(captor.getValue().getHttpMethod()).isEqualTo("POST");
        assertThat(captor.getValue().getRequestPath()).isEqualTo("/api/v1/tarefas");
        assertThat(captor.getValue().getResponseStatus()).isEqualTo(201);
    }

    @Test
    void deveRetornarAuditoriasMapeadasNaPaginaSolicitada() {
        Pageable pageable = PageRequest.of(0, 10);
        AuditLog log = new AuditLog();
        log.setActorUsername("usuario@exemplo.com");
        log.setHttpMethod("POST");
        log.setRequestPath("/api/v1/tarefas");
        log.setResponseStatus(201);
        Page<AuditLog> logs = new PageImpl<>(List.of(log), pageable, 1);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(logs);

        Page<?> result = service.findAll(pageable, null, null, null, null, null);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        var response = (com.novacode.gmud.dto.response.AuditLogResponseDto) result.getContent().getFirst();
        assertThat(response.actorUsername()).isEqualTo("usuario@exemplo.com");
        assertThat(response.responseStatus()).isEqualTo(201);
        assertThat(response.createdAt()).isNull();
    }

    @Test
    void deveAplicarTodosOsFiltrosQuandoForemInformados() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Instant fromDate = Instant.parse("2026-01-01T00:00:00Z");
        Instant toDate = Instant.parse("2026-12-31T23:59:59Z");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        // Act
        Page<?> result = service.findAll(pageable, " Usuario@Exemplo.com ", " post ", 201, fromDate, toDate);
        Page<?> blankResult = service.findAll(pageable, "   ", "   ", null, null, null);

        // Assert
        assertThat(result).isEmpty();
        assertThat(blankResult).isEmpty();
        verify(repository, org.mockito.Mockito.times(2)).findBy(any(PredicateSpecification.class), any());
    }
}
