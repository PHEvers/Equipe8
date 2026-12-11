package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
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

import com.novacode.gmud.dto.request.DecisaoExecutivaRequestDto;
import com.novacode.gmud.dto.response.DecisaoExecutivaResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.DecisaoExecutivaMapper;
import com.novacode.gmud.model.DecisaoExecutiva;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.repository.DecisaoExecutivaRepository;

@ExtendWith(MockitoExtension.class)
class DecisaoExecutivaServiceImplTest {

    @Mock private DecisaoExecutivaRepository repository;
    @Mock private DecisaoExecutivaMapper mapper;
    @InjectMocks private DecisaoExecutivaServiceImpl service;

    @Test
    void deveListarDecisoesPaginadas() {
        Pageable pageable = PageRequest.of(0, 10);
        DecisaoExecutiva entity = decisaoComProjeto();
        DecisaoExecutivaResponseDto response = mock(DecisaoExecutivaResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarTodosOsFiltrosInformados() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, DecisaoExecutiva> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<DecisaoExecutiva> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });
        UUID filtro = UUID.fromString("00000000-0000-0000-0000-000000000031");

        Page<DecisaoExecutivaResponseDto> resultado = service.findAll(pageable,
                filtro, filtro, filtro, filtro, filtro, " decisao ", true);

        assertThat(resultado).isEmpty();
    }

    @Test
    void deveBuscarDecisaoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000032");
        DecisaoExecutiva entity = decisaoComProjeto();
        DecisaoExecutivaResponseDto response = mock(DecisaoExecutivaResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveLancarExcecaoAoBuscarDecisaoInexistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000033");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveCriarDecisaoComEscopoEValoresPadrao() {
        DecisaoExecutivaRequestDto request = mock(DecisaoExecutivaRequestDto.class);
        DecisaoExecutiva entity = decisaoComProjeto();
        entity.setDecididoEm(null);
        entity.setUnidadesNotificadas(null);
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(mock(DecisaoExecutivaResponseDto.class));

        service.create(request);

        assertThat(entity.getDecididoEm()).isNotNull();
        assertThat(entity.getUnidadesNotificadas()).isFalse();
        verify(repository).save(entity);
    }

    @Test
    void deveRejeitarCriacaoSemEscopoOuComMultiplosEscopos() {
        DecisaoExecutivaRequestDto request = mock(DecisaoExecutivaRequestDto.class);
        DecisaoExecutiva semEscopo = new DecisaoExecutiva();
        when(mapper.toModel(request)).thenReturn(semEscopo);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("decisaoExecutiva.escopoExclusivo");

        DecisaoExecutiva doisEscopos = decisaoComProjeto();
        doisEscopos.setRisco(mock(com.novacode.gmud.model.RiscoProjeto.class));
        when(mapper.toModel(request)).thenReturn(doisEscopos);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void deveAtualizarDecisaoPreservandoDataAnteriorQuandoAtualizacaoRemoveData() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000034");
        DecisaoExecutivaRequestDto request = mock(DecisaoExecutivaRequestDto.class);
        OffsetDateTime dataOriginal = OffsetDateTime.parse("2026-05-02T10:15:30Z");
        DecisaoExecutiva entity = decisaoComProjeto();
        entity.setDecididoEm(dataOriginal);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        org.mockito.Mockito.doAnswer(invocation -> {
            entity.setDecididoEm(null);
            entity.setUnidadesNotificadas(null);
            return null;
        }).when(mapper).updateModel(request, entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(mock(DecisaoExecutivaResponseDto.class));

        service.update(id, request);

        assertThat(entity.getDecididoEm()).isEqualTo(dataOriginal);
        assertThat(entity.getUnidadesNotificadas()).isFalse();
    }

    @Test
    void deveExcluirDecisaoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000035");
        DecisaoExecutiva entity = decisaoComProjeto();
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).delete(entity);
    }

    private DecisaoExecutiva decisaoComProjeto() {
        DecisaoExecutiva decisao = new DecisaoExecutiva();
        decisao.setProjeto(new Projeto());
        decisao.setTipoDecisao("APROVAR");
        decisao.setTitulo("Decisão de projeto");
        return decisao;
    }

    @Test
    void devePreservarCamposQuandoPreenchidosEUsarAgoraQuandoAtualizacaoSemDataAnterior() {
        DecisaoExecutivaRequestDto request = mock(DecisaoExecutivaRequestDto.class);
        DecisaoExecutivaResponseDto response = mock(DecisaoExecutivaResponseDto.class);
        OffsetDateTime dataInformada = OffsetDateTime.parse("2026-05-05T12:00:00Z");

        DecisaoExecutiva comValores = decisaoComProjeto();
        comValores.setDecididoEm(dataInformada);
        comValores.setUnidadesNotificadas(true);

        when(mapper.toModel(request)).thenReturn(comValores);
        when(repository.save(any(DecisaoExecutiva.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toResponse(any(DecisaoExecutiva.class))).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        assertThat(comValores.getDecididoEm()).isEqualTo(dataInformada);
        assertThat(comValores.getUnidadesNotificadas()).isTrue();

        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000036");
        DecisaoExecutiva semDataOriginal = decisaoComProjeto();
        semDataOriginal.setDecididoEm(null);
        semDataOriginal.setUnidadesNotificadas(true);

        DecisaoExecutiva mantendoData = decisaoComProjeto();
        mantendoData.setDecididoEm(dataInformada);
        mantendoData.setUnidadesNotificadas(true);

        when(repository.findById(id)).thenReturn(Optional.of(semDataOriginal), Optional.of(mantendoData));
        assertThat(service.update(id, request)).isSameAs(response);
        assertThat(semDataOriginal.getDecididoEm()).isNotNull();
        assertThat(service.update(id, request)).isSameAs(response);
        assertThat(mantendoData.getDecididoEm()).isEqualTo(dataInformada);
    }
}
