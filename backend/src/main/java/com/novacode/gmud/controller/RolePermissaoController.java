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

import com.novacode.gmud.dto.request.RolePermissaoRequestDto;
import com.novacode.gmud.dto.response.RolePermissaoResponseDto;
import com.novacode.gmud.model.RolePermissao.RolePermissaoId;
import com.novacode.gmud.service.RolePermissaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/role-permissoes")
@Tag(name = "Permissões de Perfil", description = "Consulta e manutenção de permissões associadas a perfis (roles)")
public class RolePermissaoController {

    private final RolePermissaoService rolePermissaoService;

    public RolePermissaoController(RolePermissaoService rolePermissaoService) {
        this.rolePermissaoService = rolePermissaoService;
    }

    @GetMapping
    @Operation(summary = "Lista associações entre perfil e permissão com paginação e filtros")
    public ResponseEntity<Page<RolePermissaoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "id.roleId") Pageable pageable,
            @RequestParam(required = false) UUID roleId,
            @RequestParam(required = false) UUID permissaoId) {
        return ResponseEntity.ok(rolePermissaoService.findAll(pageable, roleId, permissaoId));
    }

    @GetMapping("/{roleId}/{permissaoId}")
    @Operation(summary = "Busca associação entre perfil e permissão por identificador composto")
    public ResponseEntity<RolePermissaoResponseDto> buscarPorId(
            @PathVariable UUID roleId, @PathVariable UUID permissaoId) {
        return ResponseEntity.ok(rolePermissaoService.findById(new RolePermissaoId(roleId, permissaoId)));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova associação entre perfil e permissão")
    public ResponseEntity<RolePermissaoResponseDto> criar(
            @Valid @RequestBody RolePermissaoRequestDto request) {
        RolePermissaoResponseDto created = rolePermissaoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{roleId}/{permissaoId}")
                .buildAndExpand(created.roleId(), created.permissaoId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{roleId}/{permissaoId}")
    @Operation(summary = "Atualiza uma associação entre perfil e permissão existente")
    public ResponseEntity<RolePermissaoResponseDto> atualizar(
            @PathVariable UUID roleId,
            @PathVariable UUID permissaoId,
            @Valid @RequestBody RolePermissaoRequestDto request) {
        return ResponseEntity.ok(
                rolePermissaoService.update(new RolePermissaoId(roleId, permissaoId), request));
    }

    @DeleteMapping("/{roleId}/{permissaoId}")
    @Operation(summary = "Remove uma associação entre perfil e permissão por identificador composto")
    public ResponseEntity<Void> excluir(@PathVariable UUID roleId, @PathVariable UUID permissaoId) {
        rolePermissaoService.delete(new RolePermissaoId(roleId, permissaoId));
        return ResponseEntity.noContent().build();
    }
}