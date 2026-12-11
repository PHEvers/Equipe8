package com.novacode.gmud.service;

import static com.novacode.gmud.service.ServiceTestSupport.executePredicateAndPage;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.novacode.gmud.dto.request.SprintRequestDto;
import com.novacode.gmud.dto.response.SprintResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.SprintMapper;
import com.novacode.gmud.model.Sprint;
import com.novacode.gmud.repository.SprintRepository;

@ExtendWith(MockitoExtension.class)
class SprintServiceImplTest {

    @Mock private SprintRepository repository;
    @Mock private SprintMapper mapper;
    @InjectMocks private SprintServiceImpl service;

    @Test
    @DisplayName("Deve listar sprints paginadas")
    void deveListarSprints() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Sprint entity = new Sprint();
        SprintResponseDto response = mock(SprintResponseDto.class);

        // Stub
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act
        Page<SprintResponseDto> result = service.findAll(pageable);

        // Assert
        assertThat(result.getContent()).containsExactly(response);
    }

    @Test
    @DisplayName("Deve aplicar filtros na listagem de sprints")
    void deveAplicarFiltrosNaListagem() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Stub
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        // Act
        Page<SprintResponseDto> comFiltros = service.findAll(
                pageable, UUID.randomUUID(), UUID.randomUUID(), " Sprint 1 ", " planejada ");
        Page<SprintResponseDto> semFiltros = service.findAll(pageable, null, null, " ", null);

        // Assert
        assertThat(comFiltros).isEmpty();
        assertThat(semFiltros).isEmpty();
    }

    @Test
    @DisplayName("Deve buscar sprint por ID e lançar exceção quando ausente")
    void deveBuscarPorIdEFalharQuandoAusente() {
        // Arrange
        UUID id = UUID.randomUUID();
        Sprint entity = new Sprint();
        SprintResponseDto response = mock(SprintResponseDto.class);

        // Stub
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act & Assert
        assertThat(service.findById(id)).isSameAs(response);

        UUID ausente = UUID.randomUUID();
        when(repository.findById(ausente)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(ausente))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessage("sprint.notfound");
    }

    @Test
    @DisplayName("Deve criar, atualizar e excluir sprint")
    void deveCriarAtualizarEExcluirSprint() {
        // Arrange
        UUID id = UUID.randomUUID();
        SprintRequestDto request = mock(SprintRequestDto.class);
        Sprint entity = new Sprint();
        SprintResponseDto response = mock(SprintResponseDto.class);

        // Stub
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act & Assert
        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);

        service.delete(id);
        verify(repository).delete(entity);
    }
}
