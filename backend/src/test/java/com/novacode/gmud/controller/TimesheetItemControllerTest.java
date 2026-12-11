package com.novacode.gmud.controller;

import static com.novacode.gmud.controller.ControllerMockMvcSupport.SAMPLE_ID;
import static com.novacode.gmud.controller.ControllerMockMvcSupport.sampleRecord;
import static com.novacode.gmud.controller.ControllerMockMvcSupport.standaloneMockMvc;
import static com.novacode.gmud.controller.ControllerMockMvcSupport.toJson;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.novacode.gmud.dto.request.TimesheetItemRequestDto;
import com.novacode.gmud.dto.response.TimesheetItemResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.service.TimesheetItemService;

@ExtendWith(MockitoExtension.class)
class TimesheetItemControllerTest {

    @Mock
    private TimesheetItemService service;

    @InjectMocks
    private TimesheetItemController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneMockMvc(controller);
    }

    @Test
    @DisplayName("Deve listar TimesheetItem com filtros e paginação")
    void deveListarComFiltrosEPaginacao() throws Exception {
        // Arrange
        TimesheetItemResponseDto dto = sampleRecord(TimesheetItemResponseDto.class);

        // Stub
        when(service.findAll(any(Pageable.class), eq(SAMPLE_ID), eq(SAMPLE_ID), eq(SAMPLE_ID), eq(SAMPLE_ID), eq(SAMPLE_ID), eq(LocalDate.of(2026, 6, 1)), eq("filtro"), eq("filtro"), eq("filtro"), eq(Boolean.TRUE), eq(Boolean.TRUE), eq(Boolean.TRUE)))
                .thenReturn(new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1));

        // Act & Assert
        mockMvc.perform(get("/api/v1/timesheet-itens")
                        .param("timesheetId", SAMPLE_ID.toString())
                        .param("tarefaId", SAMPLE_ID.toString())
                        .param("projetoId", SAMPLE_ID.toString())
                        .param("contratoId", SAMPLE_ID.toString())
                        .param("unidadeNegocioId", SAMPLE_ID.toString())
                        .param("dataTrabalho", "2026-06-01")
                        .param("atividade", "filtro")
                        .param("tipoJornada", "filtro")
                        .param("status", "filtro")
                        .param("faturavel", "true")
                        .param("pago", "true")
                        .param("aprovado", "true")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(SAMPLE_ID.toString()));

        verify(service).findAll(any(Pageable.class), eq(SAMPLE_ID), eq(SAMPLE_ID), eq(SAMPLE_ID), eq(SAMPLE_ID), eq(SAMPLE_ID), eq(LocalDate.of(2026, 6, 1)), eq("filtro"), eq("filtro"), eq("filtro"), eq(Boolean.TRUE), eq(Boolean.TRUE), eq(Boolean.TRUE));
    }

    @Test
    @DisplayName("Deve buscar TimesheetItem por identificador")
    void deveBuscarPorId() throws Exception {
        // Arrange
        TimesheetItemResponseDto dto = sampleRecord(TimesheetItemResponseDto.class);

        // Stub
        when(service.findById(SAMPLE_ID)).thenReturn(dto);

        // Act & Assert
        mockMvc.perform(get("/api/v1/timesheet-itens/{id}", SAMPLE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SAMPLE_ID.toString()));
    }

    @Test
    @DisplayName("Deve retornar 404 ao buscar TimesheetItem inexistente")
    void deveRetornar404QuandoNaoEncontrado() throws Exception {
        // Arrange

        // Stub
        when(service.findById(SAMPLE_ID))
                .thenThrow(new RegistroNaoEncontradoException("usuario.notfound", SAMPLE_ID));

        // Act & Assert
        mockMvc.perform(get("/api/v1/timesheet-itens/{id}", SAMPLE_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("Deve criar TimesheetItem com status 201 e cabeçalho Location")
    void deveCriarCom201ELocation() throws Exception {
        // Arrange
        TimesheetItemRequestDto request = sampleRecord(TimesheetItemRequestDto.class);
        TimesheetItemResponseDto created = sampleRecord(TimesheetItemResponseDto.class);

        // Stub
        when(service.create(any(TimesheetItemRequestDto.class))).thenReturn(created);

        // Act & Assert
        mockMvc.perform(post("/api/v1/timesheet-itens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/timesheet-itens/" + SAMPLE_ID))
                .andExpect(jsonPath("$.id").value(SAMPLE_ID.toString()));
    }

    @Test
    @DisplayName("Deve rejeitar criação de TimesheetItem com payload inválido retornando 400")
    void deveRejeitarCriacaoInvalidaCom400() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(post("/api/v1/timesheet-itens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Deve atualizar TimesheetItem existente com status 200")
    void deveAtualizarCom200() throws Exception {
        // Arrange
        TimesheetItemRequestDto request = sampleRecord(TimesheetItemRequestDto.class);
        TimesheetItemResponseDto updated = sampleRecord(TimesheetItemResponseDto.class);

        // Stub
        when(service.update(eq(SAMPLE_ID), any(TimesheetItemRequestDto.class))).thenReturn(updated);

        // Act & Assert
        mockMvc.perform(put("/api/v1/timesheet-itens/{id}", SAMPLE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SAMPLE_ID.toString()));
    }

    @Test
    @DisplayName("Deve excluir TimesheetItem existente com status 204")
    void deveExcluirCom204() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(delete("/api/v1/timesheet-itens/{id}", SAMPLE_ID))
                .andExpect(status().isNoContent());

        verify(service).delete(SAMPLE_ID);
    }
}