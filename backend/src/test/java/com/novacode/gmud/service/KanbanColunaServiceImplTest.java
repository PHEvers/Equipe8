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

import com.novacode.gmud.dto.request.KanbanColunaRequestDto;
import com.novacode.gmud.dto.response.KanbanColunaResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.KanbanColunaMapper;
import com.novacode.gmud.model.KanbanColuna;
import com.novacode.gmud.repository.KanbanColunaRepository;

@ExtendWith(MockitoExtension.class)
class KanbanColunaServiceImplTest {

    @Mock private KanbanColunaRepository repository;
    @Mock private KanbanColunaMapper mapper;
    @InjectMocks private KanbanColunaServiceImpl service;

    @Test
    void deveListarKanbanColunasPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        KanbanColuna coluna = new KanbanColuna();
        KanbanColunaResponseDto response = mock(KanbanColunaResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(coluna)));
        when(mapper.toResponse(coluna)).thenReturn(response);

        Page<KanbanColunaResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, KanbanColuna> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID unidadeId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<KanbanColuna> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<KanbanColunaResponseDto> resultado = service.findAll(pageable,
                unidadeId, " COD ", " nome ", " TODO ", " trabalho ", true);

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremKanbanColunas() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, null, null, null, null, null)).isEmpty();
    }

    @Test
    void deveBuscarKanbanColunaPorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        KanbanColuna coluna = new KanbanColuna();
        KanbanColunaResponseDto response = mock(KanbanColunaResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(coluna));
        when(mapper.toResponse(coluna)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoKanbanColunaNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("kanbanColuna.notfound");
    }

    @Test
    void deveCriarKanbanColunaConvertendoEArmazenandoOsDados() {
        KanbanColunaRequestDto request = mock(KanbanColunaRequestDto.class);
        KanbanColuna coluna = new KanbanColuna();
        KanbanColunaResponseDto response = mock(KanbanColunaResponseDto.class);
        when(mapper.toModel(request)).thenReturn(coluna);
        when(repository.save(coluna)).thenReturn(coluna);
        when(mapper.toResponse(coluna)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(coluna);
    }

    @Test
    void deveAtualizarKanbanColunaExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        KanbanColunaRequestDto request = mock(KanbanColunaRequestDto.class);
        KanbanColuna coluna = new KanbanColuna();
        KanbanColunaResponseDto response = mock(KanbanColunaResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(coluna));
        when(repository.save(coluna)).thenReturn(coluna);
        when(mapper.toResponse(coluna)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, coluna);
        verify(repository).save(coluna);
    }

    @Test
    void deveExcluirKanbanColunaExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        KanbanColuna coluna = new KanbanColuna();
        when(repository.findById(id)).thenReturn(Optional.of(coluna));

        service.delete(id);

        verify(repository).delete(coluna);
    }
}

