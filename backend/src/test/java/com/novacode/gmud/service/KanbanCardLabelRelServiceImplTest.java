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

import com.novacode.gmud.dto.request.KanbanCardLabelRelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelRelResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.KanbanCardLabelRelMapper;
import com.novacode.gmud.model.KanbanCardLabelRel;
import com.novacode.gmud.repository.KanbanCardLabelRelRepository;

@ExtendWith(MockitoExtension.class)
class KanbanCardLabelRelServiceImplTest {

    @Mock private KanbanCardLabelRelRepository repository;
    @Mock private KanbanCardLabelRelMapper mapper;
    @InjectMocks private KanbanCardLabelRelServiceImpl service;

    @Test
    void deveListarKanbanCardLabelRelsPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        KanbanCardLabelRel labelRel = new KanbanCardLabelRel();
        KanbanCardLabelRelResponseDto response = mock(KanbanCardLabelRelResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(labelRel)));
        when(mapper.toResponse(labelRel)).thenReturn(response);

        Page<KanbanCardLabelRelResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, KanbanCardLabelRel> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID unidadeId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<KanbanCardLabelRel> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<KanbanCardLabelRelResponseDto> resultado = service.findAll(pageable,
                unidadeId, unidadeId);

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremKanbanCardLabelRels() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, null)).isEmpty();
    }

    @Test
    void deveBuscarKanbanCardLabelRelPorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        KanbanCardLabelRel labelRel = new KanbanCardLabelRel();
        KanbanCardLabelRelResponseDto response = mock(KanbanCardLabelRelResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(labelRel));
        when(mapper.toResponse(labelRel)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoKanbanCardLabelRelNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("kanbanCardLabelRel.notfound");
    }

    @Test
    void deveCriarKanbanCardLabelRelConvertendoEArmazenandoOsDados() {
        KanbanCardLabelRelRequestDto request = mock(KanbanCardLabelRelRequestDto.class);
        KanbanCardLabelRel labelRel = new KanbanCardLabelRel();
        KanbanCardLabelRelResponseDto response = mock(KanbanCardLabelRelResponseDto.class);
        when(mapper.toModel(request)).thenReturn(labelRel);
        when(repository.save(labelRel)).thenReturn(labelRel);
        when(mapper.toResponse(labelRel)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(labelRel);
    }

    @Test
    void deveAtualizarKanbanCardLabelRelExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        KanbanCardLabelRelRequestDto request = mock(KanbanCardLabelRelRequestDto.class);
        KanbanCardLabelRel labelRel = new KanbanCardLabelRel();
        KanbanCardLabelRelResponseDto response = mock(KanbanCardLabelRelResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(labelRel));
        when(repository.save(labelRel)).thenReturn(labelRel);
        when(mapper.toResponse(labelRel)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, labelRel);
        verify(repository).save(labelRel);
    }

    @Test
    void deveExcluirKanbanCardLabelRelExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        KanbanCardLabelRel labelRel = new KanbanCardLabelRel();
        when(repository.findById(id)).thenReturn(Optional.of(labelRel));

        service.delete(id);

        verify(repository).delete(labelRel);
    }
}

