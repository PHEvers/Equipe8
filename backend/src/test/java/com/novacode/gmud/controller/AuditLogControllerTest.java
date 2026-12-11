package com.novacode.gmud.controller;

import static com.novacode.gmud.controller.ControllerMockMvcSupport.SAMPLE_ID;
import static com.novacode.gmud.controller.ControllerMockMvcSupport.standaloneMockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

import com.novacode.gmud.dto.response.AuditLogResponseDto;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.service.AuditLogService;

@ExtendWith(MockitoExtension.class)
class AuditLogControllerTest {

    @Mock
    private AuditLogService service;

    @InjectMocks
    private AuditLogController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneMockMvc(controller);
    }

    @Test
    @DisplayName("Deve listar logs de auditoria com filtros temporais e paginação")
    void deveListarAuditoriaComFiltrosEPaginacao() throws Exception {
        // Arrange
        Instant from = Instant.parse("2026-06-01T00:00:00Z");
        Instant to = Instant.parse("2026-06-02T00:00:00Z");
        AuditLogResponseDto dto = new AuditLogResponseDto(
                SAMPLE_ID, "ana", "POST", "/api/v1/projetos", 201, from);

        // Stub
        when(service.findAll(any(Pageable.class), eq("ana"), eq("POST"), eq(201), eq(from), eq(to)))
                .thenReturn(new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1));

        // Act & Assert
        mockMvc.perform(get("/api/v1/auditoria")
                        .param("actor", "ana")
                        .param("method", "POST")
                        .param("responseStatus", "201")
                        .param("from", from.toString())
                        .param("to", to.toString())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].actorUsername").value("ana"))
                .andExpect(jsonPath("$.content[0].httpMethod").value("POST"))
                .andExpect(jsonPath("$.content[0].responseStatus").value(201));

        verify(service).findAll(any(Pageable.class), eq("ana"), eq("POST"), eq(201), eq(from), eq(to));
    }

    @Test
    @DisplayName("Deve retornar 400 quando intervalo de datas da auditoria for inválido")
    void deveRetornar400QuandoIntervaloForInvalido() throws Exception {
        // Arrange

        // Stub
        when(service.findAll(any(Pageable.class), any(), any(), any(), any(), any()))
                .thenThrow(new RegraDeNegocioException("auditoria.intervalo.invalido"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/auditoria"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
