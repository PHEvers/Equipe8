package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static com.novacode.gmud.service.ServiceTestSupport.executePredicateAndPage;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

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

import com.novacode.gmud.dto.request.TarefaRequestDto;
import com.novacode.gmud.dto.response.TarefaResponseDto;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.TarefaMapper;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.repository.TarefaRepository;

@ExtendWith(MockitoExtension.class)
class TarefaServiceImplTest {

    @Mock private TarefaRepository repository;
    @Mock private TarefaMapper mapper;
    @InjectMocks private TarefaServiceImpl service;

    @Test
    void deveCriarTarefaValida() {
        TarefaRequestDto request = mock(TarefaRequestDto.class);
        Tarefa entity = new Tarefa();
        TarefaResponseDto response = mock(TarefaResponseDto.class);
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(entity);
    }

    @Test
    void deveRejeitarTarefaBloqueadaSemMotivo() {
        TarefaRequestDto request = mock(TarefaRequestDto.class);
        Tarefa entity = new Tarefa();
        entity.setBloqueada(true);
        when(mapper.toModel(request)).thenReturn(entity);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("tarefa.motivoBloqueioObrigatorio");
        verify(repository, never()).save(entity);
    }

    @Test
    void deveRejeitarTarefaDependenteDeSiMesma() {
        UUID id = UUID.fromString("7c5922db-9d20-45aa-b10d-5a35950b0674");
        Tarefa entity = new Tarefa();
        entity.setId(id);
        Tarefa predecessor = new Tarefa();
        predecessor.setId(id);
        entity.setTarefaPredecessora(predecessor);
        TarefaRequestDto request = mock(TarefaRequestDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> service.update(id, request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("tarefa.autoDependencia");
        verify(mapper).updateModel(request, entity);
        verify(repository, never()).save(entity);
    }

    @Test
    void deveLancarExcecaoAoBuscarTarefaInexistente() {
        UUID id = UUID.fromString("d448b8a7-46b0-48d6-8c36-58bb07c1aeda");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessage("tarefa.notfound");
    }

    @Test
    void deveAplicarFiltrosPresentesEIgnorarFiltrosVazios() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000121");

        Page<TarefaResponseDto> filtradas = service.findAll(pageable,
                id, id, id, id, " T-1 ", " Correção ", " em_andamento ", " bug ", " alta ", true);
        Page<TarefaResponseDto> semFiltros = service.findAll(pageable,
                null, null, null, null, " ", null, "", null, null, null);
        Page<TarefaResponseDto> filtrosNulos = service.findAll(pageable,
                null, null, null, null, null, null, null, null, null, false);
        Page<TarefaResponseDto> filtrosEmBranco = service.findAll(pageable,
                null, null, null, null, "", " ", " ", "", " ", null);

        assertThat(filtradas).isEmpty();
        assertThat(semFiltros).isEmpty();
        assertThat(filtrosNulos).isEmpty();
        assertThat(filtrosEmBranco).isEmpty();
    }

    @Test
    void deveAtualizarTarefaComPredecessoraDiferenteEExcluir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000122");
        Tarefa entity = new Tarefa();
        entity.setId(id);
        Tarefa predecessora = new Tarefa();
        predecessora.setId(UUID.fromString("00000000-0000-0000-0000-000000000123"));
        entity.setTarefaPredecessora(predecessora);
        entity.setBloqueada(true);
        entity.setMotivoBloqueio("Aguardando dependência externa");
        TarefaRequestDto request = mock(TarefaRequestDto.class);
        TarefaResponseDto response = mock(TarefaResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);

        service.delete(id);
        verify(repository).delete(entity);
    }

    @Test
    void devePermitirTarefaComIdSemPredecessora() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000125");
        Tarefa entity = new Tarefa();
        entity.setId(id);
        TarefaRequestDto request = mock(TarefaRequestDto.class);
        TarefaResponseDto response = mock(TarefaResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        assertThat(entity.getTarefaPredecessora()).isNull();
    }

    @Test
    void deveRejeitarMotivoDeBloqueioEmBranco() {
        TarefaRequestDto request = mock(TarefaRequestDto.class);
        Tarefa entity = new Tarefa();
        entity.setBloqueada(true);
        entity.setMotivoBloqueio("   ");
        when(mapper.toModel(request)).thenReturn(entity);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("tarefa.motivoBloqueioObrigatorio");
    }

    @Test
    void deveListarTarefasPaginadasEBuscarTarefaExistente() {
        Pageable pageable = PageRequest.of(0, 10);
        Tarefa entity = new Tarefa();
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000124");
        TarefaResponseDto response = mock(TarefaResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
        assertThat(service.findById(id)).isSameAs(response);
    }
}
