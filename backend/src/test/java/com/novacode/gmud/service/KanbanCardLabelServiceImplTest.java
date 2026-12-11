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

import com.novacode.gmud.dto.request.KanbanCardLabelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.KanbanCardLabelMapper;
import com.novacode.gmud.model.KanbanCardLabel;
import com.novacode.gmud.repository.KanbanCardLabelRepository;

@ExtendWith(MockitoExtension.class)
class KanbanCardLabelServiceImplTest {

    @Mock private KanbanCardLabelRepository repository;
    @Mock private KanbanCardLabelMapper mapper;
    @InjectMocks private KanbanCardLabelServiceImpl service;

    @Test
    void deveListarKanbanCardLabelsPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        KanbanCardLabel label = new KanbanCardLabel();
        KanbanCardLabelResponseDto response = mock(KanbanCardLabelResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(label)));
        when(mapper.toResponse(label)).thenReturn(response);

        Page<KanbanCardLabelResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, KanbanCardLabel> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID unidadeId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<KanbanCardLabel> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<KanbanCardLabelResponseDto> resultado = service.findAll(pageable,
                unidadeId, " urgent ");

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremKanbanCardLabels() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, null)).isEmpty();
    }

    @Test
    void deveBuscarKanbanCardLabelPorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        KanbanCardLabel label = new KanbanCardLabel();
        KanbanCardLabelResponseDto response = mock(KanbanCardLabelResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(label));
        when(mapper.toResponse(label)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoKanbanCardLabelNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("kanbanCardLabel.notfound");
    }

    @Test
    void deveCriarKanbanCardLabelConvertendoEArmazenandoOsDados() {
        KanbanCardLabelRequestDto request = mock(KanbanCardLabelRequestDto.class);
        KanbanCardLabel label = new KanbanCardLabel();
        KanbanCardLabelResponseDto response = mock(KanbanCardLabelResponseDto.class);
        when(mapper.toModel(request)).thenReturn(label);
        when(repository.save(label)).thenReturn(label);
        when(mapper.toResponse(label)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(label);
    }

    @Test
    void deveAtualizarKanbanCardLabelExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        KanbanCardLabelRequestDto request = mock(KanbanCardLabelRequestDto.class);
        KanbanCardLabel label = new KanbanCardLabel();
        KanbanCardLabelResponseDto response = mock(KanbanCardLabelResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(label));
        when(repository.save(label)).thenReturn(label);
        when(mapper.toResponse(label)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, label);
        verify(repository).save(label);
    }

    @Test
    void deveExcluirKanbanCardLabelExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        KanbanCardLabel label = new KanbanCardLabel();
        when(repository.findById(id)).thenReturn(Optional.of(label));

        service.delete(id);

        verify(repository).delete(label);
    }
}

