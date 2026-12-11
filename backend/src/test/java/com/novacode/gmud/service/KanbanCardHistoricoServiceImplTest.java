package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.any;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.novacode.gmud.dto.request.KanbanCardHistoricoRequestDto;
import com.novacode.gmud.dto.response.KanbanCardHistoricoResponseDto;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.KanbanCardHistoricoMapper;
import com.novacode.gmud.model.KanbanCardHistorico;
import com.novacode.gmud.model.KanbanColuna;
import com.novacode.gmud.repository.KanbanCardHistoricoRepository;

@ExtendWith(MockitoExtension.class)
class KanbanCardHistoricoServiceImplTest {

    @Mock private KanbanCardHistoricoRepository repository;
    @Mock private KanbanCardHistoricoMapper mapper;
    @InjectMocks private KanbanCardHistoricoServiceImpl service;

    @Test
    void deveImpedirMovimentacaoParaMesmaColuna() {
        UUID columnId = UUID.fromString("da6ce28e-125e-4ef2-97ef-077535cc244d");
        KanbanColuna origin = new KanbanColuna();
        origin.setId(columnId);
        KanbanColuna destination = new KanbanColuna();
        destination.setId(columnId);
        KanbanCardHistorico history = new KanbanCardHistorico();
        history.setColunaOrigem(origin);
        history.setColunaDestino(destination);
        KanbanCardHistoricoRequestDto request = org.mockito.Mockito.mock(KanbanCardHistoricoRequestDto.class);
        when(mapper.toModel(request)).thenReturn(history);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("kanbanCardHistorico.colunasIguais");
        verify(repository, never()).save(history);
    }

    @Test
    void deveRegistrarMovimentacaoEntreColunasEPreencherData() {
        KanbanColuna origin = new KanbanColuna();
        origin.setId(UUID.fromString("da6ce28e-125e-4ef2-97ef-077535cc244d"));
        KanbanColuna destination = new KanbanColuna();
        destination.setId(UUID.fromString("a0ad0786-bf52-464a-b65a-6fc9199e67be"));
        KanbanCardHistorico history = new KanbanCardHistorico();
        history.setColunaOrigem(origin);
        history.setColunaDestino(destination);
        KanbanCardHistoricoRequestDto request = org.mockito.Mockito.mock(KanbanCardHistoricoRequestDto.class);
        KanbanCardHistoricoResponseDto response = org.mockito.Mockito.mock(KanbanCardHistoricoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(history);
        when(repository.save(history)).thenReturn(history);
        when(mapper.toResponse(history)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        assertThat(history.getMovimentadoEm()).isNotNull();
        verify(repository).save(history);
    }

    @Test
    void deveListarHistoricosComPaginacao() {
        Pageable pageable = PageRequest.of(0, 10);
        KanbanCardHistorico entity = new KanbanCardHistorico();
        KanbanCardHistoricoResponseDto response = mock(KanbanCardHistoricoResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveAplicarFiltrosDeHistorico() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, KanbanCardHistorico> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<KanbanCardHistorico> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000071");

        assertThat(service.findAll(pageable, id, id, id, id)).isEmpty();
    }

    @Test
    void deveBuscarHistoricoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000072");
        KanbanCardHistorico entity = new KanbanCardHistorico();
        KanbanCardHistoricoResponseDto response = mock(KanbanCardHistoricoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoHistoricoNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000073");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveAtualizarHistoricoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000074");
        KanbanCardHistoricoRequestDto request = mock(KanbanCardHistoricoRequestDto.class);
        KanbanCardHistorico entity = new KanbanCardHistorico();
        KanbanCardHistoricoResponseDto response = mock(KanbanCardHistoricoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);
        assertThat(entity.getMovimentadoEm()).isNotNull();
    }

    @Test
    void deveExcluirHistoricoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000075");
        KanbanCardHistorico entity = new KanbanCardHistorico();
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).delete(entity);
    }

    @Test
    void devePreservarMovimentadoEmEValidarColunasParciais() {
        KanbanCardHistoricoRequestDto request = mock(KanbanCardHistoricoRequestDto.class);
        KanbanCardHistoricoResponseDto response = mock(KanbanCardHistoricoResponseDto.class);
        java.time.OffsetDateTime data = java.time.OffsetDateTime.parse("2026-06-05T10:00:00Z");

        KanbanCardHistorico apenasOrigem = new KanbanCardHistorico();
        apenasOrigem.setColunaOrigem(new KanbanColuna());
        apenasOrigem.setMovimentadoEm(data);

        KanbanCardHistorico origemSemId = new KanbanCardHistorico();
        origemSemId.setColunaOrigem(new KanbanColuna());
        origemSemId.setColunaDestino(new KanbanColuna());
        origemSemId.setMovimentadoEm(data);

        when(mapper.toModel(request)).thenReturn(apenasOrigem, origemSemId);
        when(repository.save(any(KanbanCardHistorico.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toResponse(any(KanbanCardHistorico.class))).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        assertThat(apenasOrigem.getMovimentadoEm()).isEqualTo(data);
        assertThat(service.create(request)).isSameAs(response);

        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000076");
        KanbanCardHistorico limpandoData = new KanbanCardHistorico();
        limpandoData.setMovimentadoEm(data);

        KanbanCardHistorico mantendoData = new KanbanCardHistorico();
        mantendoData.setMovimentadoEm(data);

        when(repository.findById(id)).thenReturn(Optional.of(limpandoData), Optional.of(mantendoData));
        org.mockito.Mockito.doAnswer(inv -> {
            limpandoData.setMovimentadoEm(null);
            return null;
        }).when(mapper).updateModel(request, limpandoData);

        assertThat(service.update(id, request)).isSameAs(response);
        assertThat(limpandoData.getMovimentadoEm()).isEqualTo(data);
        assertThat(service.update(id, request)).isSameAs(response);
        assertThat(mantendoData.getMovimentadoEm()).isEqualTo(data);
    }
}
