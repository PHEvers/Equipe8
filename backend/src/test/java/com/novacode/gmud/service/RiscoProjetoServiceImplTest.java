package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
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
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.novacode.gmud.dto.request.RiscoProjetoRequestDto;
import com.novacode.gmud.dto.response.RiscoProjetoResponseDto;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.RiscoProjetoMapper;
import com.novacode.gmud.model.RiscoProjeto;
import com.novacode.gmud.repository.RiscoProjetoRepository;

@ExtendWith(MockitoExtension.class)
class RiscoProjetoServiceImplTest {

    @Mock private RiscoProjetoRepository repository;
    @Mock private RiscoProjetoMapper mapper;
    @InjectMocks private RiscoProjetoServiceImpl service;

    @Test
    void deveImpedirResolucaoSemDataEvitandoPersistencia() {
        RiscoProjeto risk = new RiscoProjeto();
        risk.setStatus(RiscoProjeto.StatusRisco.RESOLVIDO);
        RiscoProjetoRequestDto request = mock(RiscoProjetoRequestDto.class);
        when(mapper.toModel(request)).thenReturn(risk);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("riscoProjeto.resolvidoEmObrigatorio");
        verify(repository, never()).save(risk);
    }

    @Test
    void deveImpedirDataDeResolucaoEnquantoRiscoPermanecerAberto() {
        RiscoProjeto risk = new RiscoProjeto();
        risk.setStatus(RiscoProjeto.StatusRisco.ABERTO);
        risk.setResolvidoEm(OffsetDateTime.parse("2026-06-20T10:00:00Z"));
        RiscoProjetoRequestDto request = mock(RiscoProjetoRequestDto.class);
        when(mapper.toModel(request)).thenReturn(risk);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("riscoProjeto.resolvidoEmNaoPermitido");
    }

    @Test
    void devePreencherDataDeIdentificacaoQuandoAusente() {
        RiscoProjeto risk = new RiscoProjeto();
        RiscoProjetoRequestDto request = mock(RiscoProjetoRequestDto.class);
        RiscoProjetoResponseDto response = mock(RiscoProjetoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(risk);
        when(repository.save(risk)).thenReturn(risk);
        when(mapper.toResponse(risk)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        assertThat(risk.getIdentificadoEm()).isNotNull();
    }

    @Test
    void deveListarRiscosPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        RiscoProjeto risk = new RiscoProjeto();
        RiscoProjetoResponseDto response = mock(RiscoProjetoResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(risk)));
        when(mapper.toResponse(risk)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarTodosOsFiltrosDeRisco() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, RiscoProjeto> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<RiscoProjeto> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        assertThat(service.findAll(pageable, UUID.fromString("00000000-0000-0000-0000-000000000081"),
                " indisponibilidade ", " prazo ", " alta ", " aberto ")).isEmpty();
    }

    @Test
    void deveBuscarRiscoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000082");
        RiscoProjeto risk = new RiscoProjeto();
        RiscoProjetoResponseDto response = mock(RiscoProjetoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(risk));
        when(mapper.toResponse(risk)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveLancarExcecaoQuandoRiscoNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000083");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveAtualizarRiscoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000084");
        RiscoProjeto risk = new RiscoProjeto();
        RiscoProjetoRequestDto request = mock(RiscoProjetoRequestDto.class);
        RiscoProjetoResponseDto response = mock(RiscoProjetoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(risk));
        org.mockito.Mockito.doAnswer(invocation -> {
            risk.setStatus(RiscoProjeto.StatusRisco.ABERTO);
            return null;
        }).when(mapper).updateModel(request, risk);
        when(repository.save(risk)).thenReturn(risk);
        when(mapper.toResponse(risk)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        assertThat(risk.getIdentificadoEm()).isNotNull();
    }

    @Test
    void deveExcluirRiscoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000085");
        RiscoProjeto risk = new RiscoProjeto();
        when(repository.findById(id)).thenReturn(Optional.of(risk));

        service.delete(id);

        verify(repository).delete(risk);
    }

    @Test
    void devePreservarDatasEValidarStatusNuloOuResolvido() {
        OffsetDateTime identifiedAt = OffsetDateTime.parse("2026-06-01T10:00:00Z");
        OffsetDateTime resolvedAt = OffsetDateTime.parse("2026-06-10T10:00:00Z");

        RiscoProjetoRequestDto request = mock(RiscoProjetoRequestDto.class);
        RiscoProjetoResponseDto response = mock(RiscoProjetoResponseDto.class);

        RiscoProjeto resolvido = new RiscoProjeto();
        resolvido.setIdentificadoEm(identifiedAt);
        resolvido.setStatus(RiscoProjeto.StatusRisco.RESOLVIDO);
        resolvido.setResolvidoEm(resolvedAt);

        RiscoProjeto statusNulo = new RiscoProjeto();
        statusNulo.setStatus(null);

        when(mapper.toModel(request)).thenReturn(resolvido, statusNulo);
        when(repository.save(any(RiscoProjeto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toResponse(any(RiscoProjeto.class))).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        assertThat(resolvido.getIdentificadoEm()).isEqualTo(identifiedAt);
        assertThat(service.create(request)).isSameAs(response);

        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000086");
        RiscoProjeto existenteComData = new RiscoProjeto();
        existenteComData.setIdentificadoEm(identifiedAt);
        existenteComData.setStatus(RiscoProjeto.StatusRisco.ABERTO);

        RiscoProjeto existenteMantendoData = new RiscoProjeto();
        existenteMantendoData.setIdentificadoEm(identifiedAt);
        existenteMantendoData.setStatus(RiscoProjeto.StatusRisco.ABERTO);

        when(repository.findById(id)).thenReturn(Optional.of(existenteComData), Optional.of(existenteMantendoData));
        org.mockito.Mockito.doAnswer(inv -> {
            existenteComData.setIdentificadoEm(null);
            return null;
        }).doAnswer(inv -> null).when(mapper).updateModel(request, existenteComData);

        assertThat(service.update(id, request)).isSameAs(response);
        assertThat(existenteComData.getIdentificadoEm()).isEqualTo(identifiedAt);
        assertThat(service.update(id, request)).isSameAs(response);
        assertThat(existenteMantendoData.getIdentificadoEm()).isEqualTo(identifiedAt);
    }
}
