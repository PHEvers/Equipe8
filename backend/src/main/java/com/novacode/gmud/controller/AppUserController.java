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

import com.novacode.gmud.dto.request.AppUserRequestDto;
import com.novacode.gmud.dto.response.AppUserResponseDto;
import com.novacode.gmud.service.AppUserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuários", description = "Consulta e manutenção de usuários do sistema")
public class AppUserController {

    private final AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @GetMapping
    @Operation(summary = "Lista usuários com paginação e filtros")
    public ResponseEntity<Page<AppUserResponseDto>> listar(
            @PageableDefault(size = 20, sort = "fullName") Pageable pageable,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String cargoFuncao,
            @RequestParam(required = false) UUID gestorId,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) Boolean mfaEnabled) {
        if (username == null && email == null && fullName == null && cargoFuncao == null
                && gestorId == null && enabled == null && mfaEnabled == null) {
            return ResponseEntity.ok(appUserService.findAll(pageable));
        }
        return ResponseEntity.ok(appUserService.findAll(
                pageable, username, email, fullName, cargoFuncao, gestorId, enabled, mfaEnabled));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca usuário por identificador")
    public ResponseEntity<AppUserResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(appUserService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo usuário")
    public ResponseEntity<AppUserResponseDto> criar(@Valid @RequestBody AppUserRequestDto request) {
        AppUserResponseDto created = appUserService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um usuário existente")
    public ResponseEntity<AppUserResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody AppUserRequestDto request) {
        return ResponseEntity.ok(appUserService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um usuário por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        appUserService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
