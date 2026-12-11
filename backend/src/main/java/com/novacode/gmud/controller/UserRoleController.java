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

import com.novacode.gmud.dto.request.UserRoleRequestDto;
import com.novacode.gmud.dto.response.UserRoleResponseDto;
import com.novacode.gmud.model.UserRole.UserRoleId;
import com.novacode.gmud.service.UserRoleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/user-roles")
@Tag(name = "Perfis de Usuário", description = "Consulta e manutenção de perfis atribuídos a usuários")
public class UserRoleController {

    private final UserRoleService userRoleService;

    public UserRoleController(UserRoleService userRoleService) {
        this.userRoleService = userRoleService;
    }

    @GetMapping
    @Operation(summary = "Lista vínculos entre usuário e perfil com paginação e filtros")
    public ResponseEntity<Page<UserRoleResponseDto>> listar(
            @PageableDefault(size = 20, sort = "id.userId") Pageable pageable,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID roleId) {
        return ResponseEntity.ok(userRoleService.findAll(pageable, userId, roleId));
    }

    @GetMapping("/{userId}/{roleId}")
    @Operation(summary = "Busca vínculo entre usuário e perfil por identificador composto")
    public ResponseEntity<UserRoleResponseDto> buscarPorId(
            @PathVariable UUID userId, @PathVariable UUID roleId) {
        return ResponseEntity.ok(userRoleService.findById(new UserRoleId(userId, roleId)));
    }

    @PostMapping
    @Operation(summary = "Cria um novo vínculo entre usuário e perfil")
    public ResponseEntity<UserRoleResponseDto> criar(@Valid @RequestBody UserRoleRequestDto request) {
        UserRoleResponseDto created = userRoleService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{userId}/{roleId}")
                .buildAndExpand(created.userId(), created.roleId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{userId}/{roleId}")
    @Operation(summary = "Atualiza um vínculo entre usuário e perfil existente")
    public ResponseEntity<UserRoleResponseDto> atualizar(
            @PathVariable UUID userId,
            @PathVariable UUID roleId,
            @Valid @RequestBody UserRoleRequestDto request) {
        return ResponseEntity.ok(
                userRoleService.update(new UserRoleId(userId, roleId), request));
    }

    @DeleteMapping("/{userId}/{roleId}")
    @Operation(summary = "Remove um vínculo entre usuário e perfil por identificador composto")
    public ResponseEntity<Void> excluir(@PathVariable UUID userId, @PathVariable UUID roleId) {
        userRoleService.delete(new UserRoleId(userId, roleId));
        return ResponseEntity.noContent().build();
    }
}