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

import com.novacode.gmud.dto.request.RolePermissaoRequestDto;
import com.novacode.gmud.dto.response.RolePermissaoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.RolePermissaoMapper;
import com.novacode.gmud.model.RolePermissao;
import com.novacode.gmud.model.RolePermissao.RolePermissaoId;
import com.novacode.gmud.repository.RolePermissaoRepository;

@ExtendWith(MockitoExtension.class)
class RolePermissaoServiceImplTest {

    @Mock private RolePermissaoRepository repository;
    @Mock private RolePermissaoMapper mapper;
    @InjectMocks private RolePermissaoServiceImpl service;

    @Test
    void deveListarVinculosPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        RolePermissao entity = new RolePermissao();
        RolePermissaoResponseDto response = mock(RolePermissaoResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveAplicarFiltrosComChaveComposta() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, RolePermissao> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<RolePermissao> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });
        UUID roleId = UUID.fromString("00000000-0000-0000-0000-000000000091");
        UUID permissaoId = UUID.fromString("00000000-0000-0000-0000-000000000092");

        assertThat(service.findAll(pageable, roleId, permissaoId)).isEmpty();
    }

    @Test
    void deveBuscarVinculoPelaChaveComposta() {
        RolePermissaoId id = id();
        RolePermissao entity = new RolePermissao();
        RolePermissaoResponseDto response = mock(RolePermissaoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveLancarExcecaoParaVinculoInexistente() {
        RolePermissaoId id = id();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveCriarVinculoRolePermissao() {
        RolePermissaoRequestDto request = mock(RolePermissaoRequestDto.class);
        RolePermissao entity = new RolePermissao();
        RolePermissaoResponseDto response = mock(RolePermissaoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void deveAtualizarVinculoExistente() {
        RolePermissaoId id = id();
        RolePermissaoRequestDto request = mock(RolePermissaoRequestDto.class);
        RolePermissao entity = new RolePermissao();
        RolePermissaoResponseDto response = mock(RolePermissaoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);
    }

    @Test
    void deveExcluirVinculoExistente() {
        RolePermissaoId id = id();
        RolePermissao entity = new RolePermissao();
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).delete(entity);
    }

    private RolePermissaoId id() {
        return new RolePermissaoId(
                UUID.fromString("00000000-0000-0000-0000-000000000091"),
                UUID.fromString("00000000-0000-0000-0000-000000000092"));
    }
}
