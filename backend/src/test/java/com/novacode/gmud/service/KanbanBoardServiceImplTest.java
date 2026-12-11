package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.novacode.gmud.dto.request.KanbanBoardRequestDto;
import com.novacode.gmud.dto.response.KanbanBoardResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.KanbanBoardMapper;
import com.novacode.gmud.model.Equipe;
import com.novacode.gmud.model.KanbanBoard;
import com.novacode.gmud.model.UnidadeNegocio;
import com.novacode.gmud.repository.KanbanBoardRepository;

@ExtendWith(MockitoExtension.class)
class KanbanBoardServiceImplTest {

    @Mock private KanbanBoardRepository repository;
    @Mock private KanbanBoardMapper mapper;
    @InjectMocks private KanbanBoardServiceImpl service;

    @Test
    void deveRejeitarBoardSemEscopo() {
        KanbanBoardRequestDto request = mock(KanbanBoardRequestDto.class);
        KanbanBoard board = new KanbanBoard();
        when(mapper.toModel(request)).thenReturn(board);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("kanbanBoard.escopoObrigatorio");
        verify(repository, never()).save(board);
    }

    @Test
    void deveExigirUnidadeQuandoEscopoForEquipe() {
        KanbanBoardRequestDto request = mock(KanbanBoardRequestDto.class);
        KanbanBoard board = new KanbanBoard();
        board.setEquipe(new Equipe());
        when(mapper.toModel(request)).thenReturn(board);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("kanbanBoard.unidadeObrigatoriaParaEscopo");
        verify(repository, never()).save(board);
    }

    @Test
    void deveAceitarBoardComEscopoDeUnidade() {
        KanbanBoardRequestDto request = mock(KanbanBoardRequestDto.class);
        KanbanBoard board = new KanbanBoard();
        board.setUnidadeNegocio(new UnidadeNegocio());
        when(mapper.toModel(request)).thenReturn(board);
        when(repository.save(board)).thenReturn(board);
        when(mapper.toResponse(board)).thenReturn(mock(com.novacode.gmud.dto.response.KanbanBoardResponseDto.class));

        service.create(request);

        verify(repository).save(board);
    }

    @Test
    void deveListarBoardsPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        KanbanBoard board = new KanbanBoard();
        KanbanBoardResponseDto response = mock(KanbanBoardResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(board)));
        when(mapper.toResponse(board)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarTodosOsFiltrosDeBoard() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, KanbanBoard> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<KanbanBoard> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000061");

        Page<KanbanBoardResponseDto> resultado = service.findAll(pageable,
                id, id, id, " BD-1 ", " Projeto ", " project ", true);

        assertThat(resultado).isEmpty();
    }

    @Test
    void deveBuscarBoardExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000062");
        KanbanBoard board = new KanbanBoard();
        KanbanBoardResponseDto response = mock(KanbanBoardResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(board));
        when(mapper.toResponse(board)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveLancarExcecaoAoBuscarBoardInexistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000063");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveAtualizarBoardExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000064");
        KanbanBoardRequestDto request = mock(KanbanBoardRequestDto.class);
        KanbanBoard board = new KanbanBoard();
        board.setUnidadeNegocio(new UnidadeNegocio());
        KanbanBoardResponseDto response = mock(KanbanBoardResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(board));
        when(repository.save(board)).thenReturn(board);
        when(mapper.toResponse(board)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, board);
    }

    @Test
    void deveExcluirBoardExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000065");
        KanbanBoard board = new KanbanBoard();
        when(repository.findById(id)).thenReturn(Optional.of(board));

        service.delete(id);

        verify(repository).delete(board);
    }

    @Test
    void deveValidarEscopoComProjetoEEquipeVinculadosAUnidade() {
        KanbanBoardRequestDto request = mock(KanbanBoardRequestDto.class);
        KanbanBoard projetoSemUnidade = new KanbanBoard();
        projetoSemUnidade.setProjeto(new com.novacode.gmud.model.Projeto());

        KanbanBoard boardCompleto = new KanbanBoard();
        boardCompleto.setUnidadeNegocio(new UnidadeNegocio());
        boardCompleto.setEquipe(new Equipe());
        boardCompleto.setProjeto(new com.novacode.gmud.model.Projeto());

        KanbanBoardResponseDto response = mock(KanbanBoardResponseDto.class);
        when(mapper.toModel(request)).thenReturn(projetoSemUnidade, boardCompleto);
        when(repository.save(boardCompleto)).thenReturn(boardCompleto);
        when(mapper.toResponse(boardCompleto)).thenReturn(response);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("kanbanBoard.unidadeObrigatoriaParaEscopo");
        assertThat(service.create(request)).isSameAs(response);
    }
}
