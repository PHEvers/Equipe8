package com.novacode.gmud.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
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

import com.novacode.gmud.dto.request.UserUnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UserUnidadeNegocioResponseDto;
import com.novacode.gmud.model.UserUnidadeNegocio.UserUnidadeNegocioId;
import com.novacode.gmud.service.UserUnidadeNegocioService;

@ExtendWith(MockitoExtension.class)
class UserUnidadeNegocioControllerTest {

    @Mock private UserUnidadeNegocioService service;
    @InjectMocks private UserUnidadeNegocioController controller;

    private final UUID userId = UUID.fromString("5fb9a0dd-dfc1-47d7-b9ea-9a7503459521");
    private final UUID unidadeId = UUID.fromString("8cd51579-0e60-495a-9242-ec449812174c");

    @AfterEach
    void limparRequestCorrente() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void deveListarVinculosComFiltrosEPaginacao() {
        var pageable = PageRequest.of(0, 10);
        var dto = new UserUnidadeNegocioResponseDto(userId, unidadeId, true);
        when(service.findAll(pageable, userId, unidadeId, true))
                .thenReturn(new PageImpl<>(List.of(dto), pageable, 1));

        var response = controller.listar(pageable, userId, unidadeId, true);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).containsExactly(dto);
        assertThat(response.getBody().getTotalElements()).isEqualTo(1);
    }

    @Test
    void deveBuscarVinculoPorChaveComposta() {
        var dto = new UserUnidadeNegocioResponseDto(userId, unidadeId, true);
        when(service.findById(new UserUnidadeNegocioId(userId, unidadeId))).thenReturn(dto);

        var response = controller.buscarPorId(userId, unidadeId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
    }

    @Test
    void deveCriarVinculoComLocationDaChaveComposta() {
        var request = mock(UserUnidadeNegocioRequestDto.class);
        var created = new UserUnidadeNegocioResponseDto(userId, unidadeId, true);
        when(service.create(request)).thenReturn(created);
        MockHttpServletRequest httpRequest = new MockHttpServletRequest("POST", "/api/v1/user-unidades-negocio");
        httpRequest.setScheme("http");
        httpRequest.setServerName("localhost");
        httpRequest.setServerPort(8080);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                httpRequest, new MockHttpServletResponse()));

        var response = controller.criar(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(created);
        assertThat(response.getHeaders().getLocation())
                .hasPath("/api/v1/user-unidades-negocio/" + userId + "/" + unidadeId);
    }

    @Test
    void deveAtualizarVinculoPorChaveComposta() {
        var request = mock(UserUnidadeNegocioRequestDto.class);
        var updated = new UserUnidadeNegocioResponseDto(userId, unidadeId, false);
        when(service.update(new UserUnidadeNegocioId(userId, unidadeId), request)).thenReturn(updated);

        var response = controller.atualizar(userId, unidadeId, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(updated);
    }

    @Test
    void deveExcluirVinculoPorChaveComposta() {
        var response = controller.excluir(userId, unidadeId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(response.getBody()).isNull();
        verify(service).delete(new UserUnidadeNegocioId(userId, unidadeId));
    }
}
