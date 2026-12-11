package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static com.novacode.gmud.service.ServiceTestSupport.executePredicateAndPage;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.novacode.gmud.dto.request.TimerSessaoRequestDto;
import com.novacode.gmud.dto.response.TimerSessaoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.TimerSessaoMapper;
import com.novacode.gmud.model.TimerSessao;
import com.novacode.gmud.repository.TimerSessaoRepository;

@ExtendWith(MockitoExtension.class)
class TimerSessaoServiceImplTest {

    @Mock private TimerSessaoRepository repository;
    @Mock private TimerSessaoMapper mapper;
    @InjectMocks private TimerSessaoServiceImpl service;

    @Test
    void deveListarSessoesComFiltrosEOmitirFiltrosVazios() {
        var pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));
        assertThat(service.findAll(pageable,
                UUID.fromString("00000000-0000-0000-0000-000000000031"),
                UUID.fromString("00000000-0000-0000-0000-000000000032"), " stopped ")).isEmpty();
        assertThat(service.findAll(pageable, null, null, " ")).isEmpty();
        assertThat(service.findAll(pageable, null, null, null)).isEmpty();
    }

    @Test
    void deveListarSemFiltrosEEncontrarPorId() {
        var pageable = PageRequest.of(0, 10);
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000033");
        TimerSessao entity = new TimerSessao();
        TimerSessaoResponseDto response = mock(TimerSessaoResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);
        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveLancarExcecaoQuandoSessaoNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000034");
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveCriarSessaoParadaComPeriodoValido() {
        TimerSessao session = new TimerSessao();
        session.setStatus(TimerSessao.StatusTimer.STOPPED);
        session.setIniciadoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        session.setFinalizadoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        TimerSessaoRequestDto request = mock(TimerSessaoRequestDto.class);
        TimerSessaoResponseDto response = mock(TimerSessaoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(session);
        when(repository.save(session)).thenReturn(session);
        when(mapper.toResponse(session)).thenReturn(response);
        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void deveAceitarSessaoParadaSemDataDeInicio() {
        TimerSessao session = new TimerSessao();
        session.setStatus(TimerSessao.StatusTimer.STOPPED);
        session.setFinalizadoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        TimerSessaoRequestDto request = mock(TimerSessaoRequestDto.class);
        TimerSessaoResponseDto response = mock(TimerSessaoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(session);
        when(repository.save(session)).thenReturn(session);
        when(mapper.toResponse(session)).thenReturn(response);
        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void deveAtualizarEExcluirSessaoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000035");
        TimerSessao session = new TimerSessao();
        session.setStatus(TimerSessao.StatusTimer.PAUSED);
        TimerSessaoRequestDto request = mock(TimerSessaoRequestDto.class);
        TimerSessaoResponseDto response = mock(TimerSessaoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(session));
        when(repository.save(session)).thenReturn(session);
        when(mapper.toResponse(session)).thenReturn(response);
        assertThat(service.update(id, request)).isSameAs(response);
        service.delete(id);
        verify(mapper).updateModel(request, session);
        verify(repository).delete(session);
    }

    @Test
    void deveRejeitarTimerPausadoComDataFinal() {
        TimerSessao session = new TimerSessao();
        session.setStatus(TimerSessao.StatusTimer.PAUSED);
        session.setFinalizadoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        TimerSessaoRequestDto request = mock(TimerSessaoRequestDto.class);
        when(mapper.toModel(request)).thenReturn(session);
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timerSessao.finalizadoEmNaoPermitido");
    }

    @Test
    void deveAceitarStatusNuloETimerRodandoSemDataFinal() {
        TimerSessaoRequestDto request = mock(TimerSessaoRequestDto.class);
        TimerSessao semStatus = new TimerSessao();
        TimerSessao rodando = new TimerSessao();
        rodando.setStatus(TimerSessao.StatusTimer.RUNNING);
        TimerSessaoResponseDto response = mock(TimerSessaoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(semStatus, rodando);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toResponse(any())).thenReturn(response);
        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void deveExigirFinalizacaoQuandoTimerParado() {
        TimerSessao session = new TimerSessao();
        session.setStatus(TimerSessao.StatusTimer.STOPPED);
        TimerSessaoRequestDto request = mock(TimerSessaoRequestDto.class);
        when(mapper.toModel(request)).thenReturn(session);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timerSessao.finalizadoEmObrigatorio");
        verify(repository, never()).save(session);
    }

    @Test
    void deveRejeitarFinalizacaoAnteriorAoInicio() {
        TimerSessao session = new TimerSessao();
        session.setStatus(TimerSessao.StatusTimer.STOPPED);
        session.setIniciadoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        session.setFinalizadoEm(OffsetDateTime.parse("2026-05-12T09:59:59Z"));
        TimerSessaoRequestDto request = mock(TimerSessaoRequestDto.class);
        when(mapper.toModel(request)).thenReturn(session);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timerSessao.periodo.invalido");
    }

    @Test
    void deveProibirDataFinalEmTimerEmAndamento() {
        TimerSessao session = new TimerSessao();
        session.setStatus(TimerSessao.StatusTimer.RUNNING);
        session.setFinalizadoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        TimerSessaoRequestDto request = mock(TimerSessaoRequestDto.class);
        when(mapper.toModel(request)).thenReturn(session);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timerSessao.finalizadoEmNaoPermitido");
    }

    @Test
    void deveProibirDataFinalEmTimerPausadoEValidarSessoesValidas() {
        TimerSessao pausedInvalid = new TimerSessao();
        pausedInvalid.setStatus(TimerSessao.StatusTimer.PAUSED);
        pausedInvalid.setFinalizadoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        TimerSessaoRequestDto request = mock(TimerSessaoRequestDto.class);

        TimerSessao pausedValid = new TimerSessao();
        pausedValid.setStatus(TimerSessao.StatusTimer.PAUSED);

        TimerSessao runningValid = new TimerSessao();
        runningValid.setStatus(TimerSessao.StatusTimer.RUNNING);

        TimerSessao stoppedWithoutInicio = new TimerSessao();
        stoppedWithoutInicio.setStatus(TimerSessao.StatusTimer.STOPPED);
        stoppedWithoutInicio.setFinalizadoEm(OffsetDateTime.parse("2026-05-12T11:00:00Z"));

        TimerSessao stoppedValid = new TimerSessao();
        stoppedValid.setStatus(TimerSessao.StatusTimer.STOPPED);
        stoppedValid.setIniciadoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        stoppedValid.setFinalizadoEm(OffsetDateTime.parse("2026-05-12T11:00:00Z"));

        TimerSessao statusNull = new TimerSessao();
        statusNull.setStatus(null);

        TimerSessaoResponseDto response = mock(TimerSessaoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(
                pausedInvalid, pausedValid, runningValid, stoppedWithoutInicio, stoppedValid, statusNull);
        when(repository.save(any(TimerSessao.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toResponse(any(TimerSessao.class))).thenReturn(response);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timerSessao.finalizadoEmNaoPermitido");
        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void deveListarBuscarAtualizarEExcluirSessoes() {
        var pageable = PageRequest.of(0, 10);
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000401");
        TimerSessao entity = new TimerSessao();
        entity.setStatus(TimerSessao.StatusTimer.RUNNING);
        TimerSessaoRequestDto request = mock(TimerSessaoRequestDto.class);
        TimerSessaoResponseDto response = mock(TimerSessaoResponseDto.class);

        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));
        when(repository.findById(id)).thenReturn(Optional.of(entity), Optional.of(entity), Optional.of(entity), Optional.empty());
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
        assertThat(service.findAll(pageable, id, id, " running ")).isEmpty();
        assertThat(service.findAll(pageable, null, null, null)).isEmpty();
        assertThat(service.findAll(pageable, null, null, "   ")).isEmpty();
        assertThat(service.findById(id)).isSameAs(response);
        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);
        service.delete(id);
        verify(repository).delete(entity);
        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessage("timerSessao.notfound");
    }
}
