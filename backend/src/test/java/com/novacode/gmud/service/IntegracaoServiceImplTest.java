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

import com.novacode.gmud.dto.request.IntegracaoRequestDto;
import com.novacode.gmud.dto.response.IntegracaoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.IntegracaoMapper;
import com.novacode.gmud.model.Integracao;
import com.novacode.gmud.repository.IntegracaoRepository;

@ExtendWith(MockitoExtension.class)
class IntegracaoServiceImplTest {

    @Mock private IntegracaoRepository repository;
    @Mock private IntegracaoMapper mapper;
    @InjectMocks private IntegracaoServiceImpl service;

    @Test
    void deveListarIntegracaosPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        Integracao integracao = new Integracao();
        IntegracaoResponseDto response = mock(IntegracaoResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(integracao)));
        when(mapper.toResponse(integracao)).thenReturn(response);

        Page<IntegracaoResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, Integracao> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID unidadeId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<Integracao> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<IntegracaoResponseDto> resultado = service.findAll(pageable,
                unidadeId, unidadeId, " Plataforma ", " api ", " jira ", true);

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremIntegracaos() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, null, " ", null, null, null)).isEmpty();
    }

    @Test
    void deveBuscarIntegracaoPorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        Integracao integracao = new Integracao();
        IntegracaoResponseDto response = mock(IntegracaoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(integracao));
        when(mapper.toResponse(integracao)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoIntegracaoNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("integracao.notfound");
    }

    @Test
    void deveCriarIntegracaoConvertendoEArmazenandoOsDados() {
        IntegracaoRequestDto request = mock(IntegracaoRequestDto.class);
        Integracao integracao = new Integracao();
        IntegracaoResponseDto response = mock(IntegracaoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(integracao);
        when(repository.save(integracao)).thenReturn(integracao);
        when(mapper.toResponse(integracao)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(integracao);
    }

    @Test
    void deveAtualizarIntegracaoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        IntegracaoRequestDto request = mock(IntegracaoRequestDto.class);
        Integracao integracao = new Integracao();
        IntegracaoResponseDto response = mock(IntegracaoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(integracao));
        when(repository.save(integracao)).thenReturn(integracao);
        when(mapper.toResponse(integracao)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, integracao);
        verify(repository).save(integracao);
    }

    @Test
    void deveExcluirIntegracaoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        Integracao integracao = new Integracao();
        when(repository.findById(id)).thenReturn(Optional.of(integracao));

        service.delete(id);

        verify(repository).delete(integracao);
    }

    @Test
    void deveRejeitarEquipeSemUnidadeDeNegocio() {
        IntegracaoRequestDto request = mock(IntegracaoRequestDto.class);
        Integracao integracao = new Integracao();
        integracao.setEquipe(new com.novacode.gmud.model.Equipe());
        when(mapper.toModel(request)).thenReturn(integracao);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("integracao.equipeSemUnidade");
    }

    @Test
    void deveAceitarIntegracaoComEquipeEUnidadeDeNegocio() {
        IntegracaoRequestDto request = mock(IntegracaoRequestDto.class);
        Integracao integracao = new Integracao();
        integracao.setEquipe(new com.novacode.gmud.model.Equipe());
        integracao.setUnidadeNegocio(new com.novacode.gmud.model.UnidadeNegocio());
        IntegracaoResponseDto response = mock(IntegracaoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(integracao);
        when(repository.save(integracao)).thenReturn(integracao);
        when(mapper.toResponse(integracao)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(integracao);
    }
}

