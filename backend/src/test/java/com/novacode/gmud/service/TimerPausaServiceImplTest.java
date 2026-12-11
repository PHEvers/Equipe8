package com.novacode.gmud.service;

import static com.novacode.gmud.service.ServiceTestSupport.executePredicateAndPage;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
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

import com.novacode.gmud.dto.request.TimerPausaRequestDto;
import com.novacode.gmud.dto.response.TimerPausaResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.TimerPausaMapper;
import com.novacode.gmud.model.TimerPausa;
import com.novacode.gmud.repository.TimerPausaRepository;

@ExtendWith(MockitoExtension.class)
class TimerPausaServiceImplTest {

    @Mock private TimerPausaRepository repository;
    @Mock private TimerPausaMapper mapper;
    @InjectMocks private TimerPausaServiceImpl service;

    @Test
    @DisplayName("Deve listar pausas de timer paginadas")
    void deveListarPausas() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        TimerPausa entity = new TimerPausa();
        TimerPausaResponseDto response = mock(TimerPausaResponseDto.class);

        // Stub
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act
        Page<TimerPausaResponseDto> result = service.findAll(pageable);

        // Assert
        assertThat(result.getContent()).containsExactly(response);
    }

    @Test
    @DisplayName("Deve filtrar pausas por sessão e flag emAndamento")
    void deveFiltrarPausas() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Stub
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        // Act
        Page<TimerPausaResponseDto> emAndamento = service.findAll(pageable, UUID.randomUUID(), true);
        Page<TimerPausaResponseDto> encerradas = service.findAll(pageable, null, false);
        Page<TimerPausaResponseDto> semFiltros = service.findAll(pageable, null, null);

        // Assert
        assertThat(emAndamento).isEmpty();
        assertThat(encerradas).isEmpty();
        assertThat(semFiltros).isEmpty();
    }

    @Test
    @DisplayName("Deve buscar por ID e falhar quando ausente")
    void deveBuscarPorIdEFalharQuandoAusente() {
        // Arrange
        UUID id = UUID.randomUUID();
        TimerPausa entity = new TimerPausa();
        TimerPausaResponseDto response = mock(TimerPausaResponseDto.class);

        // Stub
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act & Assert
        assertThat(service.findById(id)).isSameAs(response);

        UUID ausente = UUID.randomUUID();
        when(repository.findById(ausente)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(ausente))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessage("timerPausa.notfound");
    }

    @Test
    @DisplayName("Deve criar pausa válida e validar período invertido ou igual")
    void deveCriarPausaEValidarPeriodo() {
        // Arrange
        OffsetDateTime inicio = OffsetDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneOffset.UTC);
        TimerPausaRequestDto request = mock(TimerPausaRequestDto.class);

        TimerPausa validaComFim = new TimerPausa();
        validaComFim.setInicio(inicio);
        validaComFim.setFim(inicio.plusMinutes(10));

        TimerPausa emAberto = new TimerPausa();
        emAberto.setInicio(inicio);

        TimerPausa semInicio = new TimerPausa();
        semInicio.setFim(inicio);

        TimerPausa invalida = new TimerPausa();
        invalida.setInicio(inicio);
        invalida.setFim(inicio);

        TimerPausaResponseDto response = mock(TimerPausaResponseDto.class);

        // Stub
        when(mapper.toModel(request)).thenReturn(validaComFim, emAberto, semInicio, invalida);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toResponse(any())).thenReturn(response);

        // Act & Assert
        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timerPausa.periodo.invalido");
        verify(repository, never()).save(same(invalida));
    }

    @Test
    @DisplayName("Deve atualizar e excluir pausa existente")
    void deveAtualizarEExcluir() {
        // Arrange
        UUID id = UUID.randomUUID();
        OffsetDateTime inicio = OffsetDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneOffset.UTC);
        TimerPausa entity = new TimerPausa();
        entity.setInicio(inicio);
        entity.setFim(inicio.plusMinutes(5));
        TimerPausaRequestDto request = mock(TimerPausaRequestDto.class);
        TimerPausaResponseDto response = mock(TimerPausaResponseDto.class);

        // Stub
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act & Assert
        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);

        service.delete(id);
        verify(repository).delete(entity);
    }
}
