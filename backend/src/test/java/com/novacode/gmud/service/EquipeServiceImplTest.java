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

import com.novacode.gmud.dto.request.EquipeRequestDto;
import com.novacode.gmud.dto.response.EquipeResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.EquipeMapper;
import com.novacode.gmud.model.Equipe;
import com.novacode.gmud.repository.EquipeRepository;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock private EquipeRepository repository;
    @Mock private EquipeMapper mapper;
    @InjectMocks private EquipeServiceImpl service;

    @Test
    void deveListarEquipesPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        Equipe equipe = new Equipe();
        EquipeResponseDto response = mock(EquipeResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(equipe)));
        when(mapper.toResponse(equipe)).thenReturn(response);

        Page<EquipeResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, Equipe> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID unidadeId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<Equipe> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<EquipeResponseDto> resultado = service.findAll(pageable,
                unidadeId, " EQ-01 ", " Plataforma ", true);

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremEquipes() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, " ", null, null)).isEmpty();
    }

    @Test
    void deveBuscarEquipePorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        Equipe equipe = new Equipe();
        EquipeResponseDto response = mock(EquipeResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(equipe));
        when(mapper.toResponse(equipe)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoEquipeNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("equipe.notfound");
    }

    @Test
    void deveCriarEquipeConvertendoEArmazenandoOsDados() {
        EquipeRequestDto request = mock(EquipeRequestDto.class);
        Equipe equipe = new Equipe();
        EquipeResponseDto response = mock(EquipeResponseDto.class);
        when(mapper.toModel(request)).thenReturn(equipe);
        when(repository.save(equipe)).thenReturn(equipe);
        when(mapper.toResponse(equipe)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(equipe);
    }

    @Test
    void deveAtualizarEquipeExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        EquipeRequestDto request = mock(EquipeRequestDto.class);
        Equipe equipe = new Equipe();
        EquipeResponseDto response = mock(EquipeResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(equipe));
        when(repository.save(equipe)).thenReturn(equipe);
        when(mapper.toResponse(equipe)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, equipe);
        verify(repository).save(equipe);
    }

    @Test
    void deveExcluirEquipeExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        Equipe equipe = new Equipe();
        when(repository.findById(id)).thenReturn(Optional.of(equipe));

        service.delete(id);

        verify(repository).delete(equipe);
    }
}

