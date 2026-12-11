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

import com.novacode.gmud.dto.request.UserUnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UserUnidadeNegocioResponseDto;
import com.novacode.gmud.model.UserUnidadeNegocio.UserUnidadeNegocioId;
import com.novacode.gmud.service.UserUnidadeNegocioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/user-unidades-negocio")
@Tag(name = "Unidades de Negócio por Usuário", description = "Gerencia vínculos de usuários com unidades de negócio")
public class UserUnidadeNegocioController {

    private final UserUnidadeNegocioService userUnidadeNegocioService;

    public UserUnidadeNegocioController(UserUnidadeNegocioService userUnidadeNegocioService) {
        this.userUnidadeNegocioService = userUnidadeNegocioService;
    }

    @GetMapping
    @Operation(summary = "Lista vínculos entre usuários e unidades com paginação e filtros")
    public ResponseEntity<Page<UserUnidadeNegocioResponseDto>> listar(
            @PageableDefault(size = 20, sort = "id.userId") Pageable pageable,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID unidadeNegocioId,
            @RequestParam(required = false) Boolean gestorUnidade) {
        return ResponseEntity.ok(userUnidadeNegocioService.findAll(
                pageable, userId, unidadeNegocioId, gestorUnidade));
    }

    @GetMapping("/{userId}/{unidadeNegocioId}")
    @Operation(summary = "Busca vínculo entre usuário e unidade por chave composta")
    public ResponseEntity<UserUnidadeNegocioResponseDto> buscarPorId(
            @PathVariable UUID userId,
            @PathVariable UUID unidadeNegocioId) {
        return ResponseEntity.ok(userUnidadeNegocioService.findById(
                new UserUnidadeNegocioId(userId, unidadeNegocioId)));
    }

    @PostMapping
    @Operation(summary = "Cria um vínculo entre usuário e unidade")
    public ResponseEntity<UserUnidadeNegocioResponseDto> criar(
            @Valid @RequestBody UserUnidadeNegocioRequestDto request) {
        UserUnidadeNegocioResponseDto created = userUnidadeNegocioService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{userId}/{unidadeNegocioId}")
                .buildAndExpand(created.userId(), created.unidadeNegocioId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{userId}/{unidadeNegocioId}")
    @Operation(summary = "Atualiza um vínculo entre usuário e unidade")
    public ResponseEntity<UserUnidadeNegocioResponseDto> atualizar(
            @PathVariable UUID userId,
            @PathVariable UUID unidadeNegocioId,
            @Valid @RequestBody UserUnidadeNegocioRequestDto request) {
        return ResponseEntity.ok(userUnidadeNegocioService.update(
                new UserUnidadeNegocioId(userId, unidadeNegocioId), request));
    }

    @DeleteMapping("/{userId}/{unidadeNegocioId}")
    @Operation(summary = "Remove um vínculo entre usuário e unidade")
    public ResponseEntity<Void> excluir(
            @PathVariable UUID userId,
            @PathVariable UUID unidadeNegocioId) {
        userUnidadeNegocioService.delete(new UserUnidadeNegocioId(userId, unidadeNegocioId));
        return ResponseEntity.noContent().build();
    }
}
