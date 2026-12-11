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

import com.novacode.gmud.dto.request.RegistroExternoRequestDto;
import com.novacode.gmud.dto.response.RegistroExternoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.RegistroExternoMapper;
import com.novacode.gmud.model.RegistroExterno;
import com.novacode.gmud.repository.RegistroExternoRepository;

@ExtendWith(MockitoExtension.class)
class RegistroExternoServiceImplTest {

    @Mock private RegistroExternoRepository repository;
    @Mock private RegistroExternoMapper mapper;
    @InjectMocks private RegistroExternoServiceImpl service;

    @Test
    void deveListarRegistroExternosPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        RegistroExterno registro = new RegistroExterno();
        RegistroExternoResponseDto response = mock(RegistroExternoResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(registro)));
        when(mapper.toResponse(registro)).thenReturn(response);

        Page<RegistroExternoResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, RegistroExterno> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID unidadeId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<RegistroExterno> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<RegistroExternoResponseDto> resultado = service.findAll(pageable,
                unidadeId, unidadeId, " task ", " EX-1 ");

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremRegistroExternos() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, null, null, null)).isEmpty();
    }

    @Test
    void deveBuscarRegistroExternoPorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        RegistroExterno registro = new RegistroExterno();
        RegistroExternoResponseDto response = mock(RegistroExternoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(registro));
        when(mapper.toResponse(registro)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoRegistroExternoNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("registroExterno.notfound");
    }

    @Test
    void deveCriarRegistroExternoConvertendoEArmazenandoOsDados() {
        RegistroExternoRequestDto request = mock(RegistroExternoRequestDto.class);
        RegistroExterno registro = new RegistroExterno();
        RegistroExternoResponseDto response = mock(RegistroExternoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(registro);
        when(repository.save(registro)).thenReturn(registro);
        when(mapper.toResponse(registro)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(registro);
    }

    @Test
    void deveAtualizarRegistroExternoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        RegistroExternoRequestDto request = mock(RegistroExternoRequestDto.class);
        RegistroExterno registro = new RegistroExterno();
        RegistroExternoResponseDto response = mock(RegistroExternoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(registro));
        when(repository.save(registro)).thenReturn(registro);
        when(mapper.toResponse(registro)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, registro);
        verify(repository).save(registro);
    }

    @Test
    void deveExcluirRegistroExternoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        RegistroExterno registro = new RegistroExterno();
        when(repository.findById(id)).thenReturn(Optional.of(registro));

        service.delete(id);

        verify(repository).delete(registro);
    }
}

