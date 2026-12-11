package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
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

import com.novacode.gmud.dto.request.ContratoRequestDto;
import com.novacode.gmud.dto.response.ContratoResponseDto;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.ContratoMapper;
import com.novacode.gmud.model.Contrato;
import com.novacode.gmud.repository.ContratoRepository;

@ExtendWith(MockitoExtension.class)
class ContratoServiceImplTest {

    @Mock private ContratoRepository repository;
    @Mock private ContratoMapper mapper;
    @InjectMocks private ContratoServiceImpl service;

    @Test
    void deveCriarContratoComPeriodoValido() {
        ContratoRequestDto request = org.mockito.Mockito.mock(ContratoRequestDto.class);
        Contrato entity = new Contrato();
        entity.setDataInicio(LocalDate.parse("2026-01-01"));
        entity.setDataFim(LocalDate.parse("2026-12-31"));
        ContratoResponseDto response = org.mockito.Mockito.mock(ContratoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(entity);
    }

    @Test
    void deveRejeitarContratoComDataFimAnteriorAoInicio() {
        ContratoRequestDto request = org.mockito.Mockito.mock(ContratoRequestDto.class);
        Contrato entity = new Contrato();
        entity.setDataInicio(LocalDate.parse("2026-05-01"));
        entity.setDataFim(LocalDate.parse("2026-04-30"));
        when(mapper.toModel(request)).thenReturn(entity);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("contrato.periodo.invalido");
        verify(repository, never()).save(entity);
    }

    @Test
    void deveAtualizarContratoExistente() {
        java.util.UUID id = java.util.UUID.fromString("72f5cfa4-50c5-45e0-b77a-32c46f24c10e");
        Contrato entity = new Contrato();
        ContratoRequestDto request = org.mockito.Mockito.mock(ContratoRequestDto.class);
        ContratoResponseDto response = org.mockito.Mockito.mock(ContratoResponseDto.class);
        when(repository.findById(id)).thenReturn(java.util.Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);
        verify(repository).save(entity);
    }

    @Test
    void deveListarContratosPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        Contrato entity = new Contrato();
        ContratoResponseDto response = mock(ContratoResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarTodosOsFiltrosDeContrato() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, Contrato> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<Contrato> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<ContratoResponseDto> resultado = service.findAll(pageable,
                UUID.fromString("00000000-0000-0000-0000-000000000021"),
                " CT-01 ", " ACME ", " fixo ", " brl ", LocalDate.parse("2026-01-01"), true);

        assertThat(resultado).isEmpty();
    }

    @Test
    void deveBuscarContratoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000022");
        Contrato entity = new Contrato();
        ContratoResponseDto response = mock(ContratoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveLancarExcecaoAoBuscarContratoInexistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000023");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveExcluirContratoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000024");
        Contrato entity = new Contrato();
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).delete(entity);
    }

    @Test
    void deveAceitarContratoComApenasDataFimInformada() {
        ContratoRequestDto request = mock(ContratoRequestDto.class);
        Contrato entity = new Contrato();
        entity.setDataInicio(null);
        entity.setDataFim(LocalDate.parse("2026-12-31"));
        ContratoResponseDto response = mock(ContratoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(entity);
    }
}
