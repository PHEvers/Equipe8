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

import com.novacode.gmud.dto.request.KanbanBoardRequestDto;
import com.novacode.gmud.dto.response.KanbanBoardResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.service.KanbanBoardService;

@ExtendWith(MockitoExtension.class)
class KanbanBoardControllerTest {

    @Mock
    private KanbanBoardService service;

    @InjectMocks
    private KanbanBoardController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneMockMvc(controller);
    }

    @Test
    @DisplayName("Deve listar KanbanBoard com filtros e paginação")
    void deveListarComFiltrosEPaginacao() throws Exception {
        // Arrange
        KanbanBoardResponseDto dto = sampleRecord(KanbanBoardResponseDto.class);

        // Stub
        when(service.findAll(any(Pageable.class), eq(SAMPLE_ID), eq(SAMPLE_ID), eq(SAMPLE_ID), eq("filtro"), eq("filtro"), eq("filtro"), eq(Boolean.TRUE)))
                .thenReturn(new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1));

        // Act & Assert
        mockMvc.perform(get("/api/v1/kanban-boards")
                        .param("unidadeNegocioId", SAMPLE_ID.toString())
                        .param("equipeId", SAMPLE_ID.toString())
                        .param("projetoId", SAMPLE_ID.toString())
                        .param("codigo", "filtro")
                        .param("nome", "filtro")
                        .param("tipo", "filtro")
                        .param("ativo", "true")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(SAMPLE_ID.toString()));

        verify(service).findAll(any(Pageable.class), eq(SAMPLE_ID), eq(SAMPLE_ID), eq(SAMPLE_ID), eq("filtro"), eq("filtro"), eq("filtro"), eq(Boolean.TRUE));
    }

    @Test
    @DisplayName("Deve buscar KanbanBoard por identificador")
    void deveBuscarPorId() throws Exception {
        // Arrange
        KanbanBoardResponseDto dto = sampleRecord(KanbanBoardResponseDto.class);

        // Stub
        when(service.findById(SAMPLE_ID)).thenReturn(dto);

        // Act & Assert
        mockMvc.perform(get("/api/v1/kanban-boards/{id}", SAMPLE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SAMPLE_ID.toString()));
    }

    @Test
    @DisplayName("Deve retornar 404 ao buscar KanbanBoard inexistente")
    void deveRetornar404QuandoNaoEncontrado() throws Exception {
        // Arrange

        // Stub
        when(service.findById(SAMPLE_ID))
                .thenThrow(new RegistroNaoEncontradoException("usuario.notfound", SAMPLE_ID));

        // Act & Assert
        mockMvc.perform(get("/api/v1/kanban-boards/{id}", SAMPLE_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("Deve criar KanbanBoard com status 201 e cabeçalho Location")
    void deveCriarCom201ELocation() throws Exception {
        // Arrange
        KanbanBoardRequestDto request = sampleRecord(KanbanBoardRequestDto.class);
        KanbanBoardResponseDto created = sampleRecord(KanbanBoardResponseDto.class);

        // Stub
        when(service.create(any(KanbanBoardRequestDto.class))).thenReturn(created);

        // Act & Assert
        mockMvc.perform(post("/api/v1/kanban-boards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/kanban-boards/" + SAMPLE_ID))
                .andExpect(jsonPath("$.id").value(SAMPLE_ID.toString()));
    }

    @Test
    @DisplayName("Deve rejeitar criação de KanbanBoard com payload inválido retornando 400")
    void deveRejeitarCriacaoInvalidaCom400() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(post("/api/v1/kanban-boards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Deve atualizar KanbanBoard existente com status 200")
    void deveAtualizarCom200() throws Exception {
        // Arrange
        KanbanBoardRequestDto request = sampleRecord(KanbanBoardRequestDto.class);
        KanbanBoardResponseDto updated = sampleRecord(KanbanBoardResponseDto.class);

        // Stub
        when(service.update(eq(SAMPLE_ID), any(KanbanBoardRequestDto.class))).thenReturn(updated);

        // Act & Assert
        mockMvc.perform(put("/api/v1/kanban-boards/{id}", SAMPLE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(SAMPLE_ID.toString()));
    }

    @Test
    @DisplayName("Deve excluir KanbanBoard existente com status 204")
    void deveExcluirCom204() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(delete("/api/v1/kanban-boards/{id}", SAMPLE_ID))
                .andExpect(status().isNoContent());

        verify(service).delete(SAMPLE_ID);
    }
}