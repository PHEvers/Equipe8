package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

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

import com.novacode.gmud.dto.request.RoleRequestDto;
import com.novacode.gmud.dto.response.RoleResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.RoleMapper;
import com.novacode.gmud.model.Role;
import com.novacode.gmud.repository.RoleRepository;

@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

    @Mock private RoleRepository repository;
    @Mock private RoleMapper mapper;
    @InjectMocks private RoleServiceImpl service;

    @Test
    void deveListarRolesMapeandoOsResultados() {
        Pageable pageable = PageRequest.of(0, 10);
        Role role = new Role();
        RoleResponseDto response = new RoleResponseDto(UUID.randomUUID(), "ADMIN", "Admin", true);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(java.util.List.of(role)));
        when(mapper.toResponse(role)).thenReturn(response);

        Page<RoleResponseDto> result = service.findAll(pageable);

        assertThat(result.getContent()).containsExactly(response);
        verify(repository).findAll(pageable);
    }

    @Test
    void deveAplicarFiltrosInformadosNaListagem() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, Role> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<Role> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<RoleResponseDto> result = service.findAll(pageable, " Admin ", " Access ", true);

        assertThat(result).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveIgnorarFiltrosVaziosNaListagem() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, " ", null, null)).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveCriarRoleMapeandoEArmazenandoEntidade() {
        RoleRequestDto request = new RoleRequestDto("ADMIN", "Administradores", true);
        Role entity = new Role();
        RoleResponseDto response = new RoleResponseDto(UUID.randomUUID(), "ADMIN", "Administradores", true);
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(entity);
    }

    @Test
    void deveAtualizarRoleExistente() {
        UUID id = UUID.fromString("c42f7adf-7d87-4468-99fc-ae2c6ef278c7");
        RoleRequestDto request = new RoleRequestDto("EDITOR", "Editores", true);
        Role entity = new Role();
        RoleResponseDto response = new RoleResponseDto(id, "EDITOR", "Editores", true);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);
        verify(repository).save(entity);
    }

    @Test
    void deveFalharAoBuscarRoleInexistente() {
        UUID id = UUID.fromString("c42f7adf-7d87-4468-99fc-ae2c6ef278c7");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveRetornarRoleExistente() {
        UUID id = UUID.fromString("c42f7adf-7d87-4468-99fc-ae2c6ef278c7");
        Role entity = new Role();
        RoleResponseDto response = new RoleResponseDto(id, "ADMIN", "Administradores", true);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveExcluirRoleExistente() {
        UUID id = UUID.fromString("c42f7adf-7d87-4468-99fc-ae2c6ef278c7");
        Role entity = new Role();
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).delete(entity);
    }
}
