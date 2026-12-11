package com.novacode.gmud.controller;

import static com.novacode.gmud.controller.ControllerMockMvcSupport.SAMPLE_ID;
import static com.novacode.gmud.controller.ControllerMockMvcSupport.SECOND_ID;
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

import com.novacode.gmud.dto.request.RolePermissaoRequestDto;
import com.novacode.gmud.dto.response.RolePermissaoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.model.RolePermissao.RolePermissaoId;
import com.novacode.gmud.service.RolePermissaoService;

@ExtendWith(MockitoExtension.class)
class RolePermissaoControllerTest {

    @Mock
    private RolePermissaoService service;

    @InjectMocks
    private RolePermissaoController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneMockMvc(controller);
    }

    @Test
    @DisplayName("Deve listar associações role-permissão com filtros e paginação")
    void deveListarAssociacoesComFiltrosEPaginacao() throws Exception {
        // Arrange
        RolePermissaoResponseDto dto = new RolePermissaoResponseDto(SAMPLE_ID, SECOND_ID);

        // Stub
        when(service.findAll(any(Pageable.class), eq(SAMPLE_ID), eq(SECOND_ID)))
                .thenReturn(new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1));

        // Act & Assert
        mockMvc.perform(get("/api/v1/role-permissoes")
                        .param("roleId", SAMPLE_ID.toString())
                        .param("permissaoId", SECOND_ID.toString())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].roleId").value(SAMPLE_ID.toString()))
                .andExpect(jsonPath("$.content[0].permissaoId").value(SECOND_ID.toString()));
    }

    @Test
    @DisplayName("Deve buscar associação role-permissão pela chave composta")
    void deveBuscarPorChaveComposta() throws Exception {
        // Arrange
        RolePermissaoId id = new RolePermissaoId(SAMPLE_ID, SECOND_ID);
        RolePermissaoResponseDto dto = new RolePermissaoResponseDto(SAMPLE_ID, SECOND_ID);

        // Stub
        when(service.findById(id)).thenReturn(dto);

        // Act & Assert
        mockMvc.perform(get("/api/v1/role-permissoes/{roleId}/{permissaoId}", SAMPLE_ID, SECOND_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roleId").value(SAMPLE_ID.toString()))
                .andExpect(jsonPath("$.permissaoId").value(SECOND_ID.toString()));
    }

    @Test
    @DisplayName("Deve retornar 404 ao buscar associação inexistente")
    void deveRetornar404QuandoNaoEncontrado() throws Exception {
        // Arrange
        RolePermissaoId id = new RolePermissaoId(SAMPLE_ID, SECOND_ID);

        // Stub
        when(service.findById(id)).thenThrow(new RegistroNaoEncontradoException("usuario.notfound", SAMPLE_ID));

        // Act & Assert
        mockMvc.perform(get("/api/v1/role-permissoes/{roleId}/{permissaoId}", SAMPLE_ID, SECOND_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("Deve criar associação role-permissão com status 201 e Location")
    void deveCriarAssociacaoCom201ELocation() throws Exception {
        // Arrange
        RolePermissaoRequestDto request = new RolePermissaoRequestDto(SAMPLE_ID, SECOND_ID);
        RolePermissaoResponseDto created = new RolePermissaoResponseDto(SAMPLE_ID, SECOND_ID);

        // Stub
        when(service.create(request)).thenReturn(created);

        // Act & Assert
        mockMvc.perform(post("/api/v1/role-permissoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        "http://localhost/api/v1/role-permissoes/" + SAMPLE_ID + "/" + SECOND_ID))
                .andExpect(jsonPath("$.permissaoId").value(SECOND_ID.toString()));
    }

    @Test
    @DisplayName("Deve rejeitar criação inválida com status 400")
    void deveRejeitarCriacaoInvalida() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(post("/api/v1/role-permissoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Deve atualizar associação role-permissão pela chave composta")
    void deveAtualizarAssociacao() throws Exception {
        // Arrange
        RolePermissaoId id = new RolePermissaoId(SAMPLE_ID, SECOND_ID);
        RolePermissaoRequestDto request = new RolePermissaoRequestDto(SAMPLE_ID, SECOND_ID);
        RolePermissaoResponseDto updated = new RolePermissaoResponseDto(SAMPLE_ID, SECOND_ID);

        // Stub
        when(service.update(id, request)).thenReturn(updated);

        // Act & Assert
        mockMvc.perform(put("/api/v1/role-permissoes/{roleId}/{permissaoId}", SAMPLE_ID, SECOND_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roleId").value(SAMPLE_ID.toString()));
    }

    @Test
    @DisplayName("Deve excluir associação role-permissão retornando 204")
    void deveExcluirAssociacaoCom204() throws Exception {
        // Arrange
        RolePermissaoId id = new RolePermissaoId(SAMPLE_ID, SECOND_ID);

        // Stub

        // Act & Assert
        mockMvc.perform(delete("/api/v1/role-permissoes/{roleId}/{permissaoId}", SAMPLE_ID, SECOND_ID))
                .andExpect(status().isNoContent());
        verify(service).delete(id);
    }
}
