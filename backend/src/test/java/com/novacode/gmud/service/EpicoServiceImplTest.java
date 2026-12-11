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

import com.novacode.gmud.dto.request.EpicoRequestDto;
import com.novacode.gmud.dto.response.EpicoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.EpicoMapper;
import com.novacode.gmud.model.Epico;
import com.novacode.gmud.repository.EpicoRepository;

@ExtendWith(MockitoExtension.class)
class EpicoServiceImplTest {

    @Mock private EpicoRepository repository;
    @Mock private EpicoMapper mapper;
    @InjectMocks private EpicoServiceImpl service;

    @Test
    void deveListarEpicosComPaginacao() {
        Pageable pageable = PageRequest.of(0, 10);
        Epico epico = new Epico();
        EpicoResponseDto response = mock(EpicoResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(epico)));
        when(mapper.toResponse(epico)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaPesquisa() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, Epico> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<Epico> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<EpicoResponseDto> resultado = service.findAll(pageable,
                UUID.fromString("00000000-0000-0000-0000-000000000041"), " EP-1 ", " Migração ", true);

        assertThat(resultado).isEmpty();
    }

    @Test
    void deveRetornarPaginaVaziaComFiltrosOmissos() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, " ", null, null)).isEmpty();
    }

    @Test
    void deveBuscarEpicoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000042");
        Epico epico = new Epico();
        EpicoResponseDto response = mock(EpicoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(epico));
        when(mapper.toResponse(epico)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveLancarExcecaoParaEpicoInexistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000043");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveCriarEpico() {
        EpicoRequestDto request = mock(EpicoRequestDto.class);
        Epico epico = new Epico();
        EpicoResponseDto response = mock(EpicoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(epico);
        when(repository.save(epico)).thenReturn(epico);
        when(mapper.toResponse(epico)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(epico);
    }

    @Test
    void deveAtualizarEpicoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000044");
        EpicoRequestDto request = mock(EpicoRequestDto.class);
        Epico epico = new Epico();
        EpicoResponseDto response = mock(EpicoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(epico));
        when(repository.save(epico)).thenReturn(epico);
        when(mapper.toResponse(epico)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, epico);
    }

    @Test
    void deveExcluirEpicoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000045");
        Epico epico = new Epico();
        when(repository.findById(id)).thenReturn(Optional.of(epico));

        service.delete(id);

        verify(repository).delete(epico);
    }
}
