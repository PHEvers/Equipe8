package com.novacode.gmud.service;

import static com.novacode.gmud.service.ServiceTestSupport.executePredicateAndPage;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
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

import com.novacode.gmud.dto.request.SobreposicaoEscopoRequestDto;
import com.novacode.gmud.dto.response.SobreposicaoEscopoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.SobreposicaoEscopoMapper;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.SobreposicaoEscopo;
import com.novacode.gmud.repository.SobreposicaoEscopoRepository;

@ExtendWith(MockitoExtension.class)
class SobreposicaoEscopoServiceImplTest {

    @Mock private SobreposicaoEscopoRepository repository;
    @Mock private SobreposicaoEscopoMapper mapper;
    @InjectMocks private SobreposicaoEscopoServiceImpl service;

    @Test
    @DisplayName("Deve listar sobreposições de escopo paginadas")
    void deveListarPaginado() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        SobreposicaoEscopo entity = new SobreposicaoEscopo();
        SobreposicaoEscopoResponseDto response = mock(SobreposicaoEscopoResponseDto.class);

        // Stub
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act
        Page<SobreposicaoEscopoResponseDto> result = service.findAll(pageable);

        // Assert
        assertThat(result.getContent()).containsExactly(response);
    }

    @Test
    @DisplayName("Deve aplicar filtros na consulta paginada")
    void deveAplicarFiltrosNaConsulta() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Stub
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));

        // Act
        Page<SobreposicaoEscopoResponseDto> comFiltros = service.findAll(
                pageable, UUID.randomUUID(), UUID.randomUUID(), " detectada ");
        Page<SobreposicaoEscopoResponseDto> semFiltros = service.findAll(pageable, null, null, " ");

        // Assert
        assertThat(comFiltros).isEmpty();
        assertThat(semFiltros).isEmpty();
    }

    @Test
    @DisplayName("Deve buscar por ID e lançar exceção quando não encontrado")
    void deveBuscarPorIdEFalharQuandoAusente() {
        // Arrange
        UUID id = UUID.randomUUID();
        SobreposicaoEscopo entity = new SobreposicaoEscopo();
        SobreposicaoEscopoResponseDto response = mock(SobreposicaoEscopoResponseDto.class);

        // Stub
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act & Assert
        assertThat(service.findById(id)).isSameAs(response);

        UUID ausente = UUID.randomUUID();
        when(repository.findById(ausente)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(ausente))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessage("sobreposicaoEscopo.notfound");
    }

    @Test
    @DisplayName("Deve criar sobreposição quando projetos forem distintos ou ausentes")
    void deveCriarQuandoProjetosDistintosOuNulos() {
        // Arrange
        SobreposicaoEscopoRequestDto request = mock(SobreposicaoEscopoRequestDto.class);
        Projeto origem = new Projeto();
        origem.setId(UUID.randomUUID());
        Projeto destino = new Projeto();
        destino.setId(UUID.randomUUID());
        SobreposicaoEscopo distintos = new SobreposicaoEscopo();
        distintos.setProjetoOrigem(origem);
        distintos.setProjetoDestino(destino);

        SobreposicaoEscopo semDestino = new SobreposicaoEscopo();
        semDestino.setProjetoOrigem(origem);

        SobreposicaoEscopo semOrigem = new SobreposicaoEscopo();

        SobreposicaoEscopoResponseDto response = mock(SobreposicaoEscopoResponseDto.class);

        // Stub
        when(mapper.toModel(request)).thenReturn(distintos, semDestino, semOrigem);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toResponse(any())).thenReturn(response);

        // Act & Assert
        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    @DisplayName("Deve rejeitar sobreposição quando projetoOrigem e projetoDestino forem iguais")
    void deveRejeitarProjetosIguais() {
        // Arrange
        UUID mesmoProjetoId = UUID.randomUUID();
        Projeto p1 = new Projeto();
        p1.setId(mesmoProjetoId);
        Projeto p2 = new Projeto();
        p2.setId(mesmoProjetoId);
        SobreposicaoEscopo entity = new SobreposicaoEscopo();
        entity.setProjetoOrigem(p1);
        entity.setProjetoDestino(p2);
        SobreposicaoEscopoRequestDto request = mock(SobreposicaoEscopoRequestDto.class);

        // Stub
        when(mapper.toModel(request)).thenReturn(entity);

        // Act & Assert
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("sobreposicaoEscopo.projetosIguais");
        verify(repository, never()).save(entity);
    }

    @Test
    @DisplayName("Deve atualizar e excluir sobreposição existente")
    void deveAtualizarEExcluir() {
        // Arrange
        UUID id = UUID.randomUUID();
        Projeto p1 = new Projeto();
        p1.setId(UUID.randomUUID());
        Projeto p2 = new Projeto();
        p2.setId(UUID.randomUUID());
        SobreposicaoEscopo entity = new SobreposicaoEscopo();
        entity.setProjetoOrigem(p1);
        entity.setProjetoDestino(p2);
        SobreposicaoEscopoRequestDto request = mock(SobreposicaoEscopoRequestDto.class);
        SobreposicaoEscopoResponseDto response = mock(SobreposicaoEscopoResponseDto.class);

        // Stub
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        // Act & Assert
        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);

        service.delete(id);
        verify(repository).delete(entity);
    }
}
