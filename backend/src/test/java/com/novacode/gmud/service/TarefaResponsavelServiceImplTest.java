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

import com.novacode.gmud.dto.request.TarefaResponsavelRequestDto;
import com.novacode.gmud.dto.response.TarefaResponsavelResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.TarefaResponsavelMapper;
import com.novacode.gmud.model.TarefaResponsavel;
import com.novacode.gmud.repository.TarefaResponsavelRepository;

@ExtendWith(MockitoExtension.class)
class TarefaResponsavelServiceImplTest {

    @Mock private TarefaResponsavelRepository repository;
    @Mock private TarefaResponsavelMapper mapper;
    @InjectMocks private TarefaResponsavelServiceImpl service;

    @Test
    @DisplayName("Deve listar responsáveis de tarefa paginados")
    void deveListarResponsaveis() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        TarefaResponsavel entity = new TarefaResponsavel();
        TarefaResponsavelResponseDto response = mock(TarefaResponsavelResponseDto.class);

        // Stub
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act
        Page<TarefaResponsavelResponseDto> result = service.findAll(pageable);

        // Assert
        assertThat(result.getContent()).containsExactly(response);
    }

    @Test
    @DisplayName("Deve aplicar filtros na listagem de responsáveis")
    void deveAplicarFiltrosNaListagem() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Stub
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        // Act
        Page<TarefaResponsavelResponseDto> comFiltros = service.findAll(
                pageable, UUID.randomUUID(), UUID.randomUUID(), " responsavel ", true);
        Page<TarefaResponsavelResponseDto> semFiltros = service.findAll(pageable, null, null, " ", null);

        // Assert
        assertThat(comFiltros).isEmpty();
        assertThat(semFiltros).isEmpty();
    }

    @Test
    @DisplayName("Deve buscar por ID e falhar quando ausente")
    void deveBuscarPorIdEFalharQuandoAusente() {
        // Arrange
        UUID id = UUID.randomUUID();
        TarefaResponsavel entity = new TarefaResponsavel();
        TarefaResponsavelResponseDto response = mock(TarefaResponsavelResponseDto.class);

        // Stub
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act & Assert
        assertThat(service.findById(id)).isSameAs(response);

        UUID ausente = UUID.randomUUID();
        when(repository.findById(ausente)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(ausente))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessage("tarefaResponsavel.notfound");
    }

    @Test
    @DisplayName("Deve criar, atualizar e excluir responsável de tarefa")
    void deveCriarAtualizarEExcluir() {
        // Arrange
        UUID id = UUID.randomUUID();
        TarefaResponsavelRequestDto request = mock(TarefaResponsavelRequestDto.class);
        TarefaResponsavel entity = new TarefaResponsavel();
        TarefaResponsavelResponseDto response = mock(TarefaResponsavelResponseDto.class);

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
