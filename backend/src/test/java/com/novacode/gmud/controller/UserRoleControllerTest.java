package com.novacode.gmud.controller;

import static com.novacode.gmud.controller.ControllerMockMvcSupport.SAMPLE_ID;
import static com.novacode.gmud.controller.ControllerMockMvcSupport.SECOND_ID;
import static com.novacode.gmud.controller.ControllerMockMvcSupport.standaloneMockMvc;
import static com.novacode.gmud.controller.ControllerMockMvcSupport.toJson;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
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

import com.novacode.gmud.dto.request.UserRoleRequestDto;
import com.novacode.gmud.dto.response.UserRoleResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.model.UserRole.UserRoleId;
import com.novacode.gmud.service.UserRoleService;

@ExtendWith(MockitoExtension.class)
class UserRoleControllerTest {

    @Mock
    private UserRoleService service;

    @InjectMocks
    private UserRoleController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneMockMvc(controller);
    }

    @Test
    @DisplayName("Deve listar vínculos de usuário e perfil com filtros e paginação")
    void deveListarVinculosComFiltrosEPaginacao() throws Exception {
        // Arrange
        UserRoleResponseDto dto = new UserRoleResponseDto(SAMPLE_ID, SECOND_ID);

        // Stub
        when(service.findAll(any(Pageable.class), eq(SAMPLE_ID), eq(SECOND_ID)))
                .thenReturn(new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1));

        // Act & Assert
        mockMvc.perform(get("/api/v1/user-roles")
                        .param("userId", SAMPLE_ID.toString())
                        .param("roleId", SECOND_ID.toString())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].userId").value(SAMPLE_ID.toString()))
                .andExpect(jsonPath("$.content[0].roleId").value(SECOND_ID.toString()));
    }

    @Test
    @DisplayName("Deve buscar vínculo de usuário e perfil pela chave composta")
    void deveBuscarVinculoPorChaveComposta() throws Exception {
        // Arrange
        UserRoleId id = new UserRoleId(SAMPLE_ID, SECOND_ID);
        UserRoleResponseDto dto = new UserRoleResponseDto(SAMPLE_ID, SECOND_ID);

        // Stub
        when(service.findById(id)).thenReturn(dto);

        // Act & Assert
        mockMvc.perform(get("/api/v1/user-roles/{userId}/{roleId}", SAMPLE_ID, SECOND_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(SAMPLE_ID.toString()))
                .andExpect(jsonPath("$.roleId").value(SECOND_ID.toString()));
    }

    @Test
    @DisplayName("Deve retornar 404 ao buscar vínculo inexistente")
    void deveRetornar404AoBuscarVinculoInexistente() throws Exception {
        // Arrange
        UserRoleId id = new UserRoleId(SAMPLE_ID, SECOND_ID);

        // Stub
        when(service.findById(id)).thenThrow(new RegistroNaoEncontradoException("usuario.notfound", SAMPLE_ID));

        // Act & Assert
        mockMvc.perform(get("/api/v1/user-roles/{userId}/{roleId}", SAMPLE_ID, SECOND_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("Deve criar vínculo com status 201 e cabeçalho Location")
    void deveCriarVinculoCom201ELocation() throws Exception {
        // Arrange
        UserRoleRequestDto request = new UserRoleRequestDto(SAMPLE_ID, SECOND_ID);
        UserRoleResponseDto created = new UserRoleResponseDto(SAMPLE_ID, SECOND_ID);

        // Stub
        when(service.create(request)).thenReturn(created);

        // Act & Assert
        mockMvc.perform(post("/api/v1/user-roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        "http://localhost/api/v1/user-roles/" + SAMPLE_ID + "/" + SECOND_ID))
                .andExpect(jsonPath("$.userId").value(SAMPLE_ID.toString()));
    }

    @Test
    @DisplayName("Deve rejeitar criação com payload inválido retornando 400")
    void deveRejeitarCriacaoInvalidaCom400() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(post("/api/v1/user-roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Deve atualizar vínculo existente pela chave composta")
    void deveAtualizarVinculoExistente() throws Exception {
        // Arrange
        UserRoleId id = new UserRoleId(SAMPLE_ID, SECOND_ID);
        UserRoleRequestDto request = new UserRoleRequestDto(SAMPLE_ID, SECOND_ID);
        UserRoleResponseDto updated = new UserRoleResponseDto(SAMPLE_ID, SECOND_ID);

        // Stub
        when(service.update(id, request)).thenReturn(updated);

        // Act & Assert
        mockMvc.perform(put("/api/v1/user-roles/{userId}/{roleId}", SAMPLE_ID, SECOND_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roleId").value(SECOND_ID.toString()));
    }

    @Test
    @DisplayName("Deve excluir vínculo pela chave composta retornando 204")
    void deveExcluirVinculoCom204() throws Exception {
        // Arrange
        UserRoleId id = new UserRoleId(SAMPLE_ID, SECOND_ID);

        // Stub

        // Act & Assert
        mockMvc.perform(delete("/api/v1/user-roles/{userId}/{roleId}", SAMPLE_ID, SECOND_ID))
                .andExpect(status().isNoContent());
        verify(service).delete(id);
    }

    @Test
    @DisplayName("Deve retornar 404 ao excluir vínculo inexistente")
    void deveRetornar404AoExcluirInexistente() throws Exception {
        // Arrange
        UserRoleId id = new UserRoleId(SAMPLE_ID, SECOND_ID);

        // Stub
        doThrow(new RegistroNaoEncontradoException("usuario.notfound", SAMPLE_ID)).when(service).delete(id);

        // Act & Assert
        mockMvc.perform(delete("/api/v1/user-roles/{userId}/{roleId}", SAMPLE_ID, SECOND_ID))
                .andExpect(status().isNotFound());
    }
}
