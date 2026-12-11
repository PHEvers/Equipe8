package com.novacode.gmud.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.novacode.gmud.dto.request.TarefaRequestDto;
import com.novacode.gmud.dto.response.TarefaResponseDto;
import com.novacode.gmud.service.TarefaService;

@ExtendWith(MockitoExtension.class)
class TarefaControllerTest {

    @Mock private TarefaService service;
    @InjectMocks private TarefaController controller;

    @Test
    void deveRetornarPaginaDeTarefasUsandoFiltrosSuportados() {
        var pageable = PageRequest.of(0, 10);
        UUID projetoId = UUID.fromString("28d24a76-fadc-45e8-99c9-13fd924284dd");
        TarefaResponseDto task = mock(TarefaResponseDto.class);
        when(service.findAll(pageable, projetoId, null, null, null,
                "GM-1", null, "EM_ANDAMENTO", null, null, true))
                .thenReturn(new PageImpl<>(List.of(task), pageable, 1));

        var result = controller.listar(pageable, projetoId, null, null, null,
                "GM-1", null, "EM_ANDAMENTO", null, null, true);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody().getContent()).containsExactly(task);
        assertThat(result.getBody().getTotalElements()).isEqualTo(1);
        verify(service).findAll(pageable, projetoId, null, null, null,
                "GM-1", null, "EM_ANDAMENTO", null, null, true);
    }

    @Test
    void deveCriarTarefaCom201EHeaderLocation() {
        TarefaRequestDto request = mock(TarefaRequestDto.class);
        TarefaResponseDto created = mock(TarefaResponseDto.class);
        UUID id = UUID.fromString("35c92d5b-00df-44f5-a23d-26f5157bbc25");
        when(service.create(request)).thenReturn(created);
        when(created.id()).thenReturn(id);

        MockHttpServletRequest httpRequest = new MockHttpServletRequest("POST", "/api/v1/tarefas");
        httpRequest.setScheme("http");
        httpRequest.setServerName("localhost");
        httpRequest.setServerPort(8080);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                httpRequest, new MockHttpServletResponse()));
        org.springframework.http.ResponseEntity<TarefaResponseDto> result;
        try {
            result = controller.criar(request);
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isSameAs(created);
        assertThat(result.getHeaders().getLocation()).hasPath("/api/v1/tarefas/" + id);
    }

    @Test
    void deveExcluirTarefaCom204() {
        UUID id = UUID.fromString("437bb089-f39e-4803-8777-4af804d7d8b3");

        var result = controller.excluir(id);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(result.getBody()).isNull();
        verify(service).delete(id);
    }
}
