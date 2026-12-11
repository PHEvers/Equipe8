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
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.novacode.gmud.dto.request.UserUnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UserUnidadeNegocioResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.UserUnidadeNegocioMapper;
import com.novacode.gmud.model.UserUnidadeNegocio;
import com.novacode.gmud.model.UserUnidadeNegocio.UserUnidadeNegocioId;
import com.novacode.gmud.repository.UserUnidadeNegocioRepository;

@ExtendWith(MockitoExtension.class)
class UserUnidadeNegocioServiceImplTest {

    @Mock private UserUnidadeNegocioRepository repository;
    @Mock private UserUnidadeNegocioMapper mapper;
    @InjectMocks private UserUnidadeNegocioServiceImpl service;

    @Test
    void deveListarVinculosDeUsuarioEUnidadePaginados() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        UserUnidadeNegocio entity = new UserUnidadeNegocio();
        UserUnidadeNegocioResponseDto response = mock(UserUnidadeNegocioResponseDto.class);

        // Stub
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act
        Page<UserUnidadeNegocioResponseDto> resultado = service.findAll(pageable);

        // Assert
        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveAplicarFiltrosEIgnorarParametrosNulos() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000301");
        UUID unidadeId = UUID.fromString("00000000-0000-0000-0000-000000000302");

        // Stub
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        // Act
        Page<UserUnidadeNegocioResponseDto> comFiltros = service.findAll(pageable, userId, unidadeId, true);
        Page<UserUnidadeNegocioResponseDto> semFiltros = service.findAll(pageable, null, null, null);

        // Assert
        assertThat(comFiltros).isEmpty();
        assertThat(semFiltros).isEmpty();
    }

    @Test
    void deveBuscarVinculoExistenteERejeitarInexistente() {
        // Arrange
        UserUnidadeNegocioId id = new UserUnidadeNegocioId(
                UUID.fromString("00000000-0000-0000-0000-000000000303"),
                UUID.fromString("00000000-0000-0000-0000-000000000304"));
        UserUnidadeNegocio entity = new UserUnidadeNegocio();
        UserUnidadeNegocioResponseDto response = mock(UserUnidadeNegocioResponseDto.class);

        // Stub
        when(repository.findById(id)).thenReturn(Optional.of(entity), Optional.empty());
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act & Assert
        assertThat(service.findById(id)).isSameAs(response);
        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessage("userUnidadeNegocio.notfound");
    }

    @Test
    void deveCriarAtualizarEExcluirVinculo() {
        // Arrange
        UserUnidadeNegocioId id = new UserUnidadeNegocioId(
                UUID.fromString("00000000-0000-0000-0000-000000000305"),
                UUID.fromString("00000000-0000-0000-0000-000000000306"));
        UserUnidadeNegocioRequestDto request = mock(UserUnidadeNegocioRequestDto.class);
        UserUnidadeNegocio entity = new UserUnidadeNegocio();
        UserUnidadeNegocioResponseDto response = mock(UserUnidadeNegocioResponseDto.class);

        // Stub
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        // Act
        UserUnidadeNegocioResponseDto criado = service.create(request);
        UserUnidadeNegocioResponseDto atualizado = service.update(id, request);
        service.delete(id);

        // Assert
        assertThat(criado).isSameAs(response);
        assertThat(atualizado).isSameAs(response);
        verify(mapper).updateModel(request, entity);
        verify(repository).delete(entity);
    }
}
