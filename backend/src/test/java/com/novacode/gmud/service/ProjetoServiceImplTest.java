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

import com.novacode.gmud.dto.request.ProjetoRequestDto;
import com.novacode.gmud.dto.response.ProjetoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.ProjetoMapper;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.repository.ProjetoRepository;

@ExtendWith(MockitoExtension.class)
class ProjetoServiceImplTest {

    @Mock private ProjetoRepository repository;
    @Mock private ProjetoMapper mapper;
    @InjectMocks private ProjetoServiceImpl service;

    @Test
    void deveListarProjetosPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        Projeto projeto = new Projeto();
        ProjetoResponseDto response = mock(ProjetoResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(projeto)));
        when(mapper.toResponse(projeto)).thenReturn(response);

        Page<ProjetoResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, Projeto> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID responsavelId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<Projeto> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<ProjetoResponseDto> resultado = service.findAll(pageable,
                responsavelId, responsavelId, responsavelId, responsavelId, responsavelId, " PRJ-1 ", " Migração ", " em_andamento ", " alta ", true, true);

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremProjetos() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, null, null, null, null, null, null, null, null, null, null)).isEmpty();
    }

    @Test
    void deveBuscarProjetoPorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        Projeto projeto = new Projeto();
        ProjetoResponseDto response = mock(ProjetoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(projeto));
        when(mapper.toResponse(projeto)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoProjetoNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("projeto.notfound");
    }

    @Test
    void deveCriarProjetoConvertendoEArmazenandoOsDados() {
        ProjetoRequestDto request = mock(ProjetoRequestDto.class);
        Projeto projeto = new Projeto();
        ProjetoResponseDto response = mock(ProjetoResponseDto.class);
        when(mapper.toModel(request)).thenReturn(projeto);
        when(repository.save(projeto)).thenReturn(projeto);
        when(mapper.toResponse(projeto)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(projeto);
    }

    @Test
    void deveAtualizarProjetoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        ProjetoRequestDto request = mock(ProjetoRequestDto.class);
        Projeto projeto = new Projeto();
        ProjetoResponseDto response = mock(ProjetoResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(projeto));
        when(repository.save(projeto)).thenReturn(projeto);
        when(mapper.toResponse(projeto)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, projeto);
        verify(repository).save(projeto);
    }

    @Test
    void deveExcluirProjetoExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        Projeto projeto = new Projeto();
        when(repository.findById(id)).thenReturn(Optional.of(projeto));

        service.delete(id);

        verify(repository).delete(projeto);
    }
}
