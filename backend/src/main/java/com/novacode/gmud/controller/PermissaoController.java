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

import com.novacode.gmud.dto.request.PermissaoRequestDto;
import com.novacode.gmud.dto.response.PermissaoResponseDto;
import com.novacode.gmud.service.PermissaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/permissoes")
@Tag(name = "Permissões", description = "Consulta e manutenção de permissões do sistema")
public class PermissaoController {

    private final PermissaoService permissaoService;

    public PermissaoController(PermissaoService permissaoService) {
        this.permissaoService = permissaoService;
    }

    @GetMapping
    @Operation(summary = "Lista permissões com paginação e filtros")
    public ResponseEntity<Page<PermissaoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "code") Pageable pageable,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String descricao,
            @RequestParam(required = false) Boolean enabled) {
        return ResponseEntity.ok(permissaoService.findAll(
                pageable, codigo, descricao, enabled));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca permissão por identificador")
    public ResponseEntity<PermissaoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(permissaoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova permissão")
    public ResponseEntity<PermissaoResponseDto> criar(@Valid @RequestBody PermissaoRequestDto request) {
        PermissaoResponseDto created = permissaoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma permissão existente")
    public ResponseEntity<PermissaoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody PermissaoRequestDto request) {
        return ResponseEntity.ok(permissaoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma permissão por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        permissaoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
