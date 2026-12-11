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

import com.novacode.gmud.dto.request.RoleRequestDto;
import com.novacode.gmud.dto.response.RoleResponseDto;
import com.novacode.gmud.service.RoleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/roles")
@Tag(name = "Perfis (Roles)", description = "Consulta e manutenção de perfis de acesso")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    @Operation(summary = "Lista perfis com paginação e filtros")
    public ResponseEntity<Page<RoleResponseDto>> listar(
            @PageableDefault(size = 20, sort = "roleName") Pageable pageable,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Boolean enabled) {
        return ResponseEntity.ok(roleService.findAll(pageable, roleName, description, enabled));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca perfil por identificador")
    public ResponseEntity<RoleResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(roleService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo perfil")
    public ResponseEntity<RoleResponseDto> criar(@Valid @RequestBody RoleRequestDto request) {
        RoleResponseDto created = roleService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um perfil existente")
    public ResponseEntity<RoleResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody RoleRequestDto request) {
        return ResponseEntity.ok(roleService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um perfil por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        roleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}