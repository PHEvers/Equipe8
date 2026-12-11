package com.novacode.gmud.service;

import static com.novacode.gmud.service.ServiceTestSupport.executePredicateAndPage;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.novacode.gmud.dto.request.UnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UnidadeNegocioResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.UnidadeNegocioMapper;
import com.novacode.gmud.model.UnidadeNegocio;
import com.novacode.gmud.repository.UnidadeNegocioRepository;

@ExtendWith(MockitoExtension.class)
class UnidadeNegocioServiceImplTest {

    @Mock private UnidadeNegocioRepository repository;
    @Mock private UnidadeNegocioMapper mapper;
    @InjectMocks private UnidadeNegocioServiceImpl service;

    @Test
    void deveListarUnidadesPaginadas() {
        var pageable = PageRequest.of(0, 10);
        var entity = new UnidadeNegocio();
        var response = mock(UnidadeNegocioResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaListagem() {
        var pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        assertThat(service.findAll(pageable, " COD ", " Unidade ", " SP ", true)).isEmpty();
    }

    @Test
    void deveIgnorarFiltrosNulosEEmBranco() {
        var pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        assertThat(service.findAll(pageable, null, null, null, null)).isEmpty();
        assertThat(service.findAll(pageable, " ", "", "  ", false)).isEmpty();
    }

    @Test
    void deveBuscarUnidadePorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000021");
        var entity = new UnidadeNegocio();
        var response = mock(UnidadeNegocioResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveLancarExcecaoQuandoUnidadeNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000022");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("unidadeNegocio.notfound");
    }

    @Test
    void deveCriarUnidadeDeNegocio() {
        var request = mock(UnidadeNegocioRequestDto.class);
        var entity = new UnidadeNegocio();
        var response = mock(UnidadeNegocioResponseDto.class);
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(entity);
    }

    @Test
    void deveAtualizarUnidadeExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000023");
        var request = mock(UnidadeNegocioRequestDto.class);
        var entity = new UnidadeNegocio();
        var response = mock(UnidadeNegocioResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);
        verify(repository).save(entity);
    }

    @Test
    void deveExcluirUnidadeExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000024");
        var entity = new UnidadeNegocio();
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).delete(entity);
    }
}
