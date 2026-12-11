package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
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

import com.novacode.gmud.dto.request.EquipeMembroRequestDto;
import com.novacode.gmud.dto.response.EquipeMembroResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.EquipeMembroMapper;
import com.novacode.gmud.model.EquipeMembro;
import com.novacode.gmud.repository.EquipeMembroRepository;

@ExtendWith(MockitoExtension.class)
class EquipeMembroServiceImplTest {

    @Mock private EquipeMembroRepository repository;
    @Mock private EquipeMembroMapper mapper;
    @InjectMocks private EquipeMembroServiceImpl service;

    @Test
    void deveListarMembrosPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        EquipeMembro entity = new EquipeMembro();
        EquipeMembroResponseDto response = mock(EquipeMembroResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarTodosOsFiltrosInformados() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, EquipeMembro> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<EquipeMembro> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000051");

        Page<EquipeMembroResponseDto> resultado = service.findAll(pageable,
                id, id, LocalDate.parse("2026-01-01"), true);

        assertThat(resultado).isEmpty();
    }

    @Test
    void deveRetornarPaginaVaziaSemFiltros() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, null, null, null)).isEmpty();
    }

    @Test
    void deveBuscarMembroPorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000052");
        EquipeMembro entity = new EquipeMembro();
        EquipeMembroResponseDto response = mock(EquipeMembroResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveLancarExcecaoAoBuscarMembroInexistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000053");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveCriarMembroDeEquipe() {
        EquipeMembroRequestDto request = mock(EquipeMembroRequestDto.class);
        EquipeMembro entity = new EquipeMembro();
        EquipeMembroResponseDto response = mock(EquipeMembroResponseDto.class);
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void deveAtualizarMembroExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000054");
        EquipeMembroRequestDto request = mock(EquipeMembroRequestDto.class);
        EquipeMembro entity = new EquipeMembro();
        EquipeMembroResponseDto response = mock(EquipeMembroResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);
    }

    @Test
    void deveExcluirMembroExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000055");
        EquipeMembro entity = new EquipeMembro();
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).delete(entity);
    }
}
