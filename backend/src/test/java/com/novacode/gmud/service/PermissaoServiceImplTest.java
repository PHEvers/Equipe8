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

import com.novacode.gmud.dto.request.PermissaoRequestDto;
import com.novacode.gmud.dto.response.PermissaoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.PermissaoMapper;
import com.novacode.gmud.model.Permissao;
import com.novacode.gmud.repository.PermissaoRepository;

@ExtendWith(MockitoExtension.class)
class PermissaoServiceImplTest {

    @Mock private PermissaoRepository repository;
    @Mock private PermissaoMapper mapper;
    @InjectMocks private PermissaoServiceImpl service;

    @Test
    void deveListarPermissaosPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        Permissao permissao = new Permissao();
        PermissaoResponseDto response = mock(PermissaoResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(permissao)));
        when(mapper.toResponse(permissao)).thenReturn(response);

        Page<PermissaoResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, Permissao> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID unidadeId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<Permissao> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<PermissaoResponseDto> resultado = service.findAll(pageable,
                " RULE:READ ", " Leitura ", true);

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremPermissaos() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, null, null)).isEmpty();
    }

    @Test
    void deveBuscarPermissaoPorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        Permissao permissao = new Permissao();
        PermissaoResponseDto response = mock(PermissaoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(permissao));
        when(mapper.toResponse(permissao)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoPermissaoNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("permissao.notfound");
    }

    @Test
    void deveCriarPermissaoConvertendoEArmazenandoOsDados() {
        PermissaoRequestDto request = mock(PermissaoRequestDto.class);
        Permissao permissao = new Permissao();
        PermissaoResponseDto response = mock(PermissaoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(permissao);
        when(repository.save(permissao)).thenReturn(permissao);
        when(mapper.toResponse(permissao)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(permissao);
    }

    @Test
    void deveAtualizarPermissaoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        PermissaoRequestDto request = mock(PermissaoRequestDto.class);
        Permissao permissao = new Permissao();
        PermissaoResponseDto response = mock(PermissaoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(permissao));
        when(repository.save(permissao)).thenReturn(permissao);
        when(mapper.toResponse(permissao)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, permissao);
        verify(repository).save(permissao);
    }

    @Test
    void deveExcluirPermissaoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        Permissao permissao = new Permissao();
        when(repository.findById(id)).thenReturn(Optional.of(permissao));

        service.delete(id);

        verify(repository).delete(permissao);
    }
}

