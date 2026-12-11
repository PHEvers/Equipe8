package com.novacode.gmud.controller;

import java.net.URI;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.novacode.gmud.dto.request.RegistroExternoRequestDto;
import com.novacode.gmud.dto.response.RegistroExternoResponseDto;
import com.novacode.gmud.service.RegistroExternoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/registros-externos")
@Tag(name = "Registros Externos", description = "Consulta e manutenção de registros externos sincronizados")
public class RegistroExternoController {

    private final RegistroExternoService registroExternoService;

    public RegistroExternoController(RegistroExternoService registroExternoService) {
        this.registroExternoService = registroExternoService;
    }

    @GetMapping
    @Operation(summary = "Lista registros externos com paginação e filtros")
    public ResponseEntity<Page<RegistroExternoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "sincronizadoEm") Pageable pageable,
            @RequestParam(required = false) UUID integracaoId,
            @RequestParam(required = false) UUID tarefaId,
            @RequestParam(required = false) String tipoRegistro,
            @RequestParam(required = false) String identificadorExterno) {
        return ResponseEntity.ok(registroExternoService.findAll(
                pageable, integracaoId, tarefaId, tipoRegistro, identificadorExterno));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca registro externo por identificador")
    public ResponseEntity<RegistroExternoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(registroExternoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo registro externo")
    public ResponseEntity<RegistroExternoResponseDto> criar(
            @Valid @RequestBody RegistroExternoRequestDto request) {
        RegistroExternoResponseDto created = registroExternoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um registro externo existente")
    public ResponseEntity<RegistroExternoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody RegistroExternoRequestDto request) {
        return ResponseEntity.ok(registroExternoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um registro externo por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        registroExternoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}