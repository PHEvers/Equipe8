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

import com.novacode.gmud.dto.request.KanbanCardRequestDto;
import com.novacode.gmud.dto.response.KanbanCardResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.KanbanCardMapper;
import com.novacode.gmud.model.KanbanCard;
import com.novacode.gmud.repository.KanbanCardRepository;

@ExtendWith(MockitoExtension.class)
class KanbanCardServiceImplTest {

    @Mock private KanbanCardRepository repository;
    @Mock private KanbanCardMapper mapper;
    @InjectMocks private KanbanCardServiceImpl service;

    @Test
    void deveListarKanbanCardsPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        KanbanCard card = new KanbanCard();
        KanbanCardResponseDto response = mock(KanbanCardResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(card)));
        when(mapper.toResponse(card)).thenReturn(response);

        Page<KanbanCardResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, KanbanCard> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID unidadeId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<KanbanCard> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<KanbanCardResponseDto> resultado = service.findAll(pageable,
                unidadeId, unidadeId, unidadeId);

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremKanbanCards() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, null, null)).isEmpty();
    }

    @Test
    void deveBuscarKanbanCardPorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        KanbanCard card = new KanbanCard();
        KanbanCardResponseDto response = mock(KanbanCardResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(card));
        when(mapper.toResponse(card)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoKanbanCardNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("kanbanCard.notfound");
    }

    @Test
    void deveCriarKanbanCardConvertendoEArmazenandoOsDados() {
        KanbanCardRequestDto request = mock(KanbanCardRequestDto.class);
        KanbanCard card = new KanbanCard();
        KanbanCardResponseDto response = mock(KanbanCardResponseDto.class);
        when(mapper.toModel(request)).thenReturn(card);
        when(repository.save(card)).thenReturn(card);
        when(mapper.toResponse(card)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(card);
    }

    @Test
    void deveAtualizarKanbanCardExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        KanbanCardRequestDto request = mock(KanbanCardRequestDto.class);
        KanbanCard card = new KanbanCard();
        KanbanCardResponseDto response = mock(KanbanCardResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(card));
        when(repository.save(card)).thenReturn(card);
        when(mapper.toResponse(card)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, card);
        verify(repository).save(card);
    }

    @Test
    void deveExcluirKanbanCardExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        KanbanCard card = new KanbanCard();
        when(repository.findById(id)).thenReturn(Optional.of(card));

        service.delete(id);

        verify(repository).delete(card);
    }
}

