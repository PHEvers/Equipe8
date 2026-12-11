package com.novacode.gmud.service;

import static com.novacode.gmud.service.ServiceTestSupport.executePredicateAndPage;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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

import com.novacode.gmud.dto.request.SincronizacaoRequestDto;
import com.novacode.gmud.dto.response.SincronizacaoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.SincronizacaoMapper;
import com.novacode.gmud.model.Sincronizacao;
import com.novacode.gmud.repository.SincronizacaoRepository;

@ExtendWith(MockitoExtension.class)
class SincronizacaoServiceImplTest {

    @Mock private SincronizacaoRepository repository;
    @Mock private SincronizacaoMapper mapper;
    @InjectMocks private SincronizacaoServiceImpl service;

    @Test
    @DisplayName("Deve listar sincronizações paginadas")
    void deveListarSincronizacoesPaginadas() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Sincronizacao entity = new Sincronizacao();
        SincronizacaoResponseDto response = mock(SincronizacaoResponseDto.class);

        // Stub
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act
        Page<SincronizacaoResponseDto> result = service.findAll(pageable);

        // Assert
        assertThat(result.getContent()).containsExactly(response);
    }

    @Test
    @DisplayName("Deve aplicar filtros comErros true, false e nulos na busca paginada")
    void deveAplicarFiltrosNaBuscaPaginada() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        UUID integracaoId = UUID.randomUUID();

        // Stub
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        // Act
        Page<SincronizacaoResponseDto> comErros = service.findAll(pageable, integracaoId, " concluida ", true);
        Page<SincronizacaoResponseDto> semErros = service.findAll(pageable, null, " ", false);
        Page<SincronizacaoResponseDto> semFiltros = service.findAll(pageable, null, null, null);

        // Assert
        assertThat(comErros).isEmpty();
        assertThat(semErros).isEmpty();
        assertThat(semFiltros).isEmpty();
    }

    @Test
    @DisplayName("Deve buscar sincronização por ID e falhar quando ausente")
    void deveBuscarPorIdEFalharQuandoAusente() {
        // Arrange
        UUID id = UUID.randomUUID();
        Sincronizacao entity = new Sincronizacao();
        SincronizacaoResponseDto response = mock(SincronizacaoResponseDto.class);

        // Stub
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act & Assert
        assertThat(service.findById(id)).isSameAs(response);

        UUID ausente = UUID.randomUUID();
        when(repository.findById(ausente)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(ausente))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessage("sincronizacao.notfound");
    }

    @Test
    @DisplayName("Deve criar sincronização válida com início e fim coerentes")
    void deveCriarSincronizacaoValida() {
        // Arrange
        OffsetDateTime inicio = OffsetDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneOffset.UTC);
        SincronizacaoRequestDto request = mock(SincronizacaoRequestDto.class);
        Sincronizacao entity = new Sincronizacao();
        entity.setStatus(Sincronizacao.StatusSincronizacao.CONCLUIDA);
        entity.setInicio(inicio);
        entity.setFim(inicio.plusMinutes(5));
        SincronizacaoResponseDto response = mock(SincronizacaoResponseDto.class);

        // Stub
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act
        SincronizacaoResponseDto result = service.create(request);

        // Assert
        assertThat(result).isSameAs(response);
        verify(repository).save(entity);
    }

    @Test
    @DisplayName("Deve exigir fim quando status for CONCLUIDA ou ERRO e rejeitar período invertido")
    void deveValidarConsistenciaDeStatusEPeriodo() {
        // Arrange
        OffsetDateTime agora = OffsetDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneOffset.UTC);
        SincronizacaoRequestDto request = mock(SincronizacaoRequestDto.class);

        Sincronizacao concluidaSemFim = new Sincronizacao();
        concluidaSemFim.setStatus(Sincronizacao.StatusSincronizacao.CONCLUIDA);

        Sincronizacao erroSemFim = new Sincronizacao();
        erroSemFim.setStatus(Sincronizacao.StatusSincronizacao.ERRO);

        Sincronizacao periodoInvertido = new Sincronizacao();
        periodoInvertido.setStatus(Sincronizacao.StatusSincronizacao.EM_ANDAMENTO);
        periodoInvertido.setInicio(agora);
        periodoInvertido.setFim(agora.minusSeconds(1));

        Sincronizacao statusNulo = new Sincronizacao();
        statusNulo.setStatus(null);
        statusNulo.setInicio(agora);
        statusNulo.setFim(null);

        // Stub
        when(mapper.toModel(request)).thenReturn(concluidaSemFim, erroSemFim, periodoInvertido, statusNulo);
        when(repository.save(statusNulo)).thenReturn(statusNulo);
        when(mapper.toResponse(statusNulo)).thenReturn(mock(SincronizacaoResponseDto.class));

        // Act & Assert
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("sincronizacao.fimObrigatorio");
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("sincronizacao.fimObrigatorio");
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("sincronizacao.periodo.invalido");
        verify(repository, never()).save(concluidaSemFim);

        service.create(request);
        verify(repository).save(statusNulo);
    }

    @Test
    @DisplayName("Deve atualizar e excluir sincronização existente")
    void deveAtualizarEExcluirSincronizacao() {
        // Arrange
        UUID id = UUID.randomUUID();
        Sincronizacao entity = new Sincronizacao();
        entity.setStatus(Sincronizacao.StatusSincronizacao.PENDENTE);
        SincronizacaoRequestDto request = mock(SincronizacaoRequestDto.class);
        SincronizacaoResponseDto response = mock(SincronizacaoResponseDto.class);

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
