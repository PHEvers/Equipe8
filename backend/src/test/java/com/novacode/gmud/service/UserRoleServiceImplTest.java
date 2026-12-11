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

import com.novacode.gmud.dto.request.UserRoleRequestDto;
import com.novacode.gmud.dto.response.UserRoleResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.UserRoleMapper;
import com.novacode.gmud.model.UserRole;
import com.novacode.gmud.model.UserRole.UserRoleId;
import com.novacode.gmud.repository.UserRoleRepository;

@ExtendWith(MockitoExtension.class)
class UserRoleServiceImplTest {

    @Mock private UserRoleRepository repository;
    @Mock private UserRoleMapper mapper;
    @InjectMocks private UserRoleServiceImpl service;

    @Test
    void deveListarVinculosDeUsuarioEPapelPaginados() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        UserRole entity = new UserRole();
        UserRoleResponseDto response = mock(UserRoleResponseDto.class);

        // Stub
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act
        Page<UserRoleResponseDto> resultado = service.findAll(pageable);

        // Assert
        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveAplicarFiltrosEIgnorarParametrosNulos() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000201");
        UUID roleId = UUID.fromString("00000000-0000-0000-0000-000000000202");

        // Stub
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        // Act
        Page<UserRoleResponseDto> comFiltros = service.findAll(pageable, userId, roleId);
        Page<UserRoleResponseDto> semFiltros = service.findAll(pageable, null, null);

        // Assert
        assertThat(comFiltros).isEmpty();
        assertThat(semFiltros).isEmpty();
    }

    @Test
    void deveBuscarVinculoExistenteERejeitarInexistente() {
        // Arrange
        UserRoleId id = new UserRoleId(
                UUID.fromString("00000000-0000-0000-0000-000000000203"),
                UUID.fromString("00000000-0000-0000-0000-000000000204"));
        UserRole entity = new UserRole();
        UserRoleResponseDto response = mock(UserRoleResponseDto.class);

        // Stub
        when(repository.findById(id)).thenReturn(Optional.of(entity), Optional.empty());
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act & Assert
        assertThat(service.findById(id)).isSameAs(response);
        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessage("userRole.notfound");
    }

    @Test
    void deveCriarAtualizarEExcluirVinculo() {
        // Arrange
        UserRoleId id = new UserRoleId(
                UUID.fromString("00000000-0000-0000-0000-000000000205"),
                UUID.fromString("00000000-0000-0000-0000-000000000206"));
        UserRoleRequestDto request = mock(UserRoleRequestDto.class);
        UserRole entity = new UserRole();
        UserRoleResponseDto response = mock(UserRoleResponseDto.class);

        // Stub
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        // Act
        UserRoleResponseDto criado = service.create(request);
        UserRoleResponseDto atualizado = service.update(id, request);
        service.delete(id);

        // Assert
        assertThat(criado).isSameAs(response);
        assertThat(atualizado).isSameAs(response);
        verify(mapper).updateModel(request, entity);
        verify(repository).delete(entity);
    }
}
