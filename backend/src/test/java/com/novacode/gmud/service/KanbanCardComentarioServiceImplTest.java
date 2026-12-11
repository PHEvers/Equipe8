package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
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

import com.novacode.gmud.dto.request.KanbanCardComentarioRequestDto;
import com.novacode.gmud.dto.response.KanbanCardComentarioResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.KanbanCardComentarioMapper;
import com.novacode.gmud.model.KanbanCardComentario;
import com.novacode.gmud.repository.KanbanCardComentarioRepository;

@ExtendWith(MockitoExtension.class)
class KanbanCardComentarioServiceImplTest {

    @Mock private KanbanCardComentarioRepository repository;
    @Mock private KanbanCardComentarioMapper mapper;
    @InjectMocks private KanbanCardComentarioServiceImpl service;

    @Test
    void deveListarKanbanCardComentariosPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        KanbanCardComentario comentario = new KanbanCardComentario();
        KanbanCardComentarioResponseDto response = mock(KanbanCardComentarioResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(comentario)));
        when(mapper.toResponse(comentario)).thenReturn(response);

        Page<KanbanCardComentarioResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, KanbanCardComentario> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID unidadeId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<KanbanCardComentario> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<KanbanCardComentarioResponseDto> resultado = service.findAll(pageable,
                unidadeId, unidadeId, " Texto de teste ");

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremKanbanCardComentarios() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, null, " ")).isEmpty();
    }

    @Test
    void deveBuscarKanbanCardComentarioPorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        KanbanCardComentario comentario = new KanbanCardComentario();
        KanbanCardComentarioResponseDto response = mock(KanbanCardComentarioResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(comentario));
        when(mapper.toResponse(comentario)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoKanbanCardComentarioNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("kanbanCardComentario.notfound");
    }

    @Test
    void deveCriarKanbanCardComentarioConvertendoEArmazenandoOsDados() {
        KanbanCardComentarioRequestDto request = mock(KanbanCardComentarioRequestDto.class);
        KanbanCardComentario comentario = new KanbanCardComentario();
        KanbanCardComentarioResponseDto response = mock(KanbanCardComentarioResponseDto.class);
        when(mapper.toModel(request)).thenReturn(comentario);
        when(repository.save(comentario)).thenReturn(comentario);
        when(mapper.toResponse(comentario)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(comentario);
    }

    @Test
    void deveAtualizarKanbanCardComentarioExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        KanbanCardComentarioRequestDto request = mock(KanbanCardComentarioRequestDto.class);
        KanbanCardComentario comentario = new KanbanCardComentario();
        KanbanCardComentarioResponseDto response = mock(KanbanCardComentarioResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(comentario));
        when(repository.save(comentario)).thenReturn(comentario);
        when(mapper.toResponse(comentario)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, comentario);
        verify(repository).save(comentario);
    }

    @Test
    void deveExcluirKanbanCardComentarioExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        KanbanCardComentario comentario = new KanbanCardComentario();
        when(repository.findById(id)).thenReturn(Optional.of(comentario));

        service.delete(id);

        verify(repository).delete(comentario);
    }
}

