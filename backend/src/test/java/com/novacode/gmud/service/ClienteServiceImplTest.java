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

import com.novacode.gmud.dto.request.ClienteRequestDto;
import com.novacode.gmud.dto.response.ClienteResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.ClienteMapper;
import com.novacode.gmud.model.Cliente;
import com.novacode.gmud.repository.ClienteRepository;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock private ClienteRepository repository;
    @Mock private ClienteMapper mapper;
    @InjectMocks private ClienteServiceImpl service;

    @Test
    void deveListarClientesPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        Cliente cliente = new Cliente();
        ClienteResponseDto response = mock(ClienteResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(cliente)));
        when(mapper.toResponse(cliente)).thenReturn(response);

        Page<ClienteResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, Cliente> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID responsavelId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<Cliente> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<ClienteResponseDto> resultado = service.findAll(pageable,
                " COD-1 ", " ACME ", " TECNOLOGIA ", " 123 ", responsavelId, true);

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremClientes() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, " ", null, "", null, null, null)).isEmpty();
    }

    @Test
    void deveBuscarClientePorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        Cliente cliente = new Cliente();
        ClienteResponseDto response = mock(ClienteResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(cliente));
        when(mapper.toResponse(cliente)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoClienteNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("cliente.notfound");
    }

    @Test
    void deveCriarClienteConvertendoEArmazenandoOsDados() {
        ClienteRequestDto request = mock(ClienteRequestDto.class);
        Cliente cliente = new Cliente();
        ClienteResponseDto response = mock(ClienteResponseDto.class);
        when(mapper.toModel(request)).thenReturn(cliente);
        when(repository.save(cliente)).thenReturn(cliente);
        when(mapper.toResponse(cliente)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(cliente);
    }

    @Test
    void deveAtualizarClienteExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        ClienteRequestDto request = mock(ClienteRequestDto.class);
        Cliente cliente = new Cliente();
        ClienteResponseDto response = mock(ClienteResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(cliente));
        when(repository.save(cliente)).thenReturn(cliente);
        when(mapper.toResponse(cliente)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, cliente);
        verify(repository).save(cliente);
    }

    @Test
    void deveExcluirClienteExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        Cliente cliente = new Cliente();
        when(repository.findById(id)).thenReturn(Optional.of(cliente));

        service.delete(id);

        verify(repository).delete(cliente);
    }
}
