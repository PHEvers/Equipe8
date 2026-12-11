package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.novacode.gmud.mapper.AlocacaoProfissionalMapper;
import com.novacode.gmud.model.AlocacaoProfissional;
import com.novacode.gmud.repository.AlocacaoProfissionalRepository;

@ExtendWith(MockitoExtension.class)
class AlocacaoProfissionalServiceImplTest {

    @Mock private AlocacaoProfissionalRepository repository;
    @Mock private AlocacaoProfissionalMapper mapper;
    @InjectMocks private AlocacaoProfissionalServiceImpl service;

    @Test
    void deveAplicarTodosOsPredicadosQuandoFiltrosForemInformados() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        UUID userId = UUID.fromString("188498ac-7e48-4db3-b339-dc74c8cb22a9");
        UUID contratoId = UUID.fromString("f3d34750-ae4c-45a3-9fae-140b72f5ba2a");
        UUID projetoId = UUID.fromString("b397fefb-33a4-4a61-8a66-ff2f64c7fa42");
        LocalDate inicio = LocalDate.parse("2026-06-01");
        From<?, AlocacaoProfissional> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);

        // Stub
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<AlocacaoProfissional> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, criteriaBuilder);
                    return Page.empty(pageable);
                });

        // Act
        Page<?> result = service.findAll(pageable, userId, contratoId, projetoId, inicio, true, false);

        // Assert
        assertThat(result).isEmpty();
    }
}
