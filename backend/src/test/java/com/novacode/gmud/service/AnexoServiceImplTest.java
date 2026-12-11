package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static com.novacode.gmud.service.ServiceTestSupport.executePredicateAndPage;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.novacode.gmud.dto.request.AnexoRequestDto;
import com.novacode.gmud.dto.response.AnexoResponseDto;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.AnexoMapper;
import com.novacode.gmud.model.Anexo;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.model.KanbanCard;
import com.novacode.gmud.model.TimesheetItem;
import com.novacode.gmud.repository.AnexoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.PredicateSpecification;

@ExtendWith(MockitoExtension.class)
class AnexoServiceImplTest {

    @Mock private AnexoRepository repository;
    @Mock private AnexoMapper mapper;
    @InjectMocks private AnexoServiceImpl service;

    @Test
    void deveRejeitarAnexoSemReferenciaDeNegocio() {
        AnexoRequestDto request = org.mockito.Mockito.mock(AnexoRequestDto.class);
        Anexo entity = new Anexo();
        when(mapper.toModel(request)).thenReturn(entity);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("anexo.referenciaObrigatoria");
        verify(repository, never()).save(entity);
    }

    @Test
    void deveCriarAnexoVinculadoAUmaTarefa() {
        AnexoRequestDto request = org.mockito.Mockito.mock(AnexoRequestDto.class);
        Anexo entity = new Anexo();
        entity.setTarefa(new Tarefa());
        AnexoResponseDto response = org.mockito.Mockito.mock(AnexoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(entity);
    }

    @Test
    void deveAceitarAnexoVinculadoACardOuItemDeTimesheet() {
        AnexoRequestDto request = org.mockito.Mockito.mock(AnexoRequestDto.class);
        Anexo doCard = new Anexo();
        doCard.setKanbanCard(new KanbanCard());
        Anexo doTimesheet = new Anexo();
        doTimesheet.setTimesheetItem(new TimesheetItem());
        AnexoResponseDto response = org.mockito.Mockito.mock(AnexoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(doCard, doTimesheet);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toResponse(any())).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
        verify(repository, times(2)).save(any());
    }

    @Test
    @DisplayName("Deve listar anexos paginados e converter os resultados")
    void deveListarAnexosPaginados() {
        var pageable = PageRequest.of(0, 10);
        Anexo entity = new Anexo();
        AnexoResponseDto response = org.mockito.Mockito.mock(AnexoResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(java.util.List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        Page<AnexoResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
        verify(repository).findAll(pageable);
    }

    @Test
    void deveAplicarFiltrosInformadosNaListagem() {
        var pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        Page<AnexoResponseDto> resultado = service.findAll(pageable,
                UUID.fromString("00000000-0000-0000-0000-000000000001"),
                UUID.fromString("00000000-0000-0000-0000-000000000002"),
                UUID.fromString("00000000-0000-0000-0000-000000000003"),
                UUID.fromString("00000000-0000-0000-0000-000000000004"),
                " evidencia ", " Relatorio.PDF ");

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveIgnorarFiltrosNulosEEmBranco() {
        var pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        assertThat(service.findAll(pageable, null, null, null, null, null, null)).isEmpty();
        assertThat(service.findAll(pageable, null, null, null, null, " ", "")).isEmpty();
    }

    @Test
    void deveBuscarAnexoPorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000005");
        Anexo entity = new Anexo();
        AnexoResponseDto response = org.mockito.Mockito.mock(AnexoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveLancarExcecaoAoBuscarAnexoInexistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000006");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveAtualizarAnexoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000007");
        AnexoRequestDto request = org.mockito.Mockito.mock(AnexoRequestDto.class);
        Anexo entity = new Anexo();
        entity.setTarefa(new Tarefa());
        AnexoResponseDto response = org.mockito.Mockito.mock(AnexoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);
        verify(repository).save(entity);
    }

    @Test
    void deveExcluirAnexoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000008");
        Anexo entity = new Anexo();
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).delete(entity);
    }
}
