package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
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

import com.novacode.gmud.dto.request.TimesheetItemRequestDto;
import com.novacode.gmud.dto.response.TimesheetItemResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.TimesheetItemMapper;
import com.novacode.gmud.model.TimesheetItem;
import com.novacode.gmud.repository.TimesheetItemRepository;

@ExtendWith(MockitoExtension.class)
class TimesheetItemServiceImplTest {

    @Mock private TimesheetItemRepository repository;
    @Mock private TimesheetItemMapper mapper;
    @InjectMocks private TimesheetItemServiceImpl service;

    @Test
    void deveListarItensDeTimesheetPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        TimesheetItem item = new TimesheetItem();
        TimesheetItemResponseDto response = mock(TimesheetItemResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(item)));
        when(mapper.toResponse(item)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarTodosOsFiltrosDeTimesheetItem() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, TimesheetItem> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<TimesheetItem> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000101");

        Page<TimesheetItemResponseDto> resultado = service.findAll(pageable,
                id, id, id, id, id, LocalDate.parse("2026-03-10"),
                " desenvolvimento ", " normal ", " pendente ", true, false, true);

        assertThat(resultado).isEmpty();
    }

    @Test
    void deveIgnorarFiltrosOmissosEVazios() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, null, null, null, null, null,
                " ", null, "", null, null, null)).isEmpty();
    }

    @Test
    void deveBuscarItemExistenteEInformarQuandoAusente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000102");
        TimesheetItem item = new TimesheetItem();
        TimesheetItemResponseDto response = mock(TimesheetItemResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(item));
        when(mapper.toResponse(item)).thenReturn(response);
        assertThat(service.findById(id)).isSameAs(response);

        UUID missing = UUID.fromString("00000000-0000-0000-0000-000000000103");
        when(repository.findById(missing)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(missing))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveCriarItemComMinutosConsistentes() {
        TimesheetItemRequestDto request = mock(TimesheetItemRequestDto.class);
        TimesheetItem item = itemValido();
        TimesheetItemResponseDto response = mock(TimesheetItemResponseDto.class);
        when(mapper.toModel(request)).thenReturn(item);
        when(repository.save(item)).thenReturn(item);
        when(mapper.toResponse(item)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(item);
    }

    @Test
    void deveRejeitarDuracaoNaoPositivaOuMinutosInconsistentes() {
        TimesheetItemRequestDto request = mock(TimesheetItemRequestDto.class);
        TimesheetItem zero = new TimesheetItem();
        TimesheetItem inconsistente = new TimesheetItem();
        inconsistente.setMinutosNormais(60);
        inconsistente.setMinutosExtras(15);
        inconsistente.setMinutosTrabalhados(90);
        when(mapper.toModel(request)).thenReturn(zero, inconsistente);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timesheetItem.minutos.inconsistentes");
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timesheetItem.minutos.inconsistentes");
    }

    @Test
    void deveImpedirPagamentoSemAprovacaoOuSemFaturabilidade() {
        TimesheetItemRequestDto request = mock(TimesheetItemRequestDto.class);
        TimesheetItem semAprovacao = itemValido();
        semAprovacao.setPago(true);
        semAprovacao.setAprovado(false);
        TimesheetItem naoFaturavel = itemValido();
        naoFaturavel.setPago(true);
        naoFaturavel.setAprovado(true);
        naoFaturavel.setFaturavel(false);
        when(mapper.toModel(request)).thenReturn(semAprovacao, naoFaturavel);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timesheetItem.pagamento.invalido");
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timesheetItem.pagamento.invalido");
    }

    @Test
    void deveAtualizarEExcluirItemExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000104");
        TimesheetItem item = itemValido();
        TimesheetItemRequestDto request = mock(TimesheetItemRequestDto.class);
        TimesheetItemResponseDto response = mock(TimesheetItemResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(item));
        org.mockito.Mockito.doAnswer(invocation -> {
            item.setMinutosNormais(30);
            item.setMinutosExtras(15);
            item.setMinutosTrabalhados(45);
            return null;
        }).when(mapper).updateModel(request, item);
        when(repository.save(item)).thenReturn(item);
        when(mapper.toResponse(item)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, item);
        service.delete(id);
        verify(repository).delete(item);
    }

    private TimesheetItem itemValido() {
        TimesheetItem item = new TimesheetItem();
        item.setMinutosNormais(60);
        item.setMinutosExtras(15);
        item.setMinutosTrabalhados(75);
        item.setPago(false);
        item.setAprovado(false);
        item.setFaturavel(false);
        return item;
    }

    @Test
    void deveTratarMinutosNulosEAceitarItemPagoQuandoAprovadoEFaturavel() {
        TimesheetItemRequestDto request = mock(TimesheetItemRequestDto.class);
        TimesheetItem comMinutosNulos = new TimesheetItem();
        comMinutosNulos.setMinutosNormais(null);
        comMinutosNulos.setMinutosExtras(null);
        comMinutosNulos.setMinutosTrabalhados(null);

        TimesheetItem pagoValido = itemValido();
        pagoValido.setPago(true);
        pagoValido.setAprovado(true);
        pagoValido.setFaturavel(true);

        TimesheetItemResponseDto response = mock(TimesheetItemResponseDto.class);
        when(mapper.toModel(request)).thenReturn(comMinutosNulos, pagoValido);
        when(repository.save(pagoValido)).thenReturn(pagoValido);
        when(mapper.toResponse(pagoValido)).thenReturn(response);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timesheetItem.minutos.inconsistentes");
        assertThat(service.create(request)).isSameAs(response);
    }
}
