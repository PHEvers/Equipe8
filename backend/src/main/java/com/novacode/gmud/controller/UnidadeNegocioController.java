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

import com.novacode.gmud.dto.request.UnidadeNegocioRequestDto;
import com.novacode.gmud.dto.response.UnidadeNegocioResponseDto;
import com.novacode.gmud.service.UnidadeNegocioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/unidades-negocio")
@Tag(name = "Unidades de Negócio", description = "Consulta e manutenção de unidades de negócio")
public class UnidadeNegocioController {

    private final UnidadeNegocioService unidadeNegocioService;

    public UnidadeNegocioController(UnidadeNegocioService unidadeNegocioService) {
        this.unidadeNegocioService = unidadeNegocioService;
    }

    @GetMapping
    @Operation(summary = "Lista unidades de negócio com paginação e filtros")
    public ResponseEntity<Page<UnidadeNegocioResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String sigla,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(unidadeNegocioService.findAll(
                pageable, codigo, nome, sigla, ativo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca unidade de negócio por identificador")
    public ResponseEntity<UnidadeNegocioResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(unidadeNegocioService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova unidade de negócio")
    public ResponseEntity<UnidadeNegocioResponseDto> criar(@Valid @RequestBody UnidadeNegocioRequestDto request) {
        UnidadeNegocioResponseDto created = unidadeNegocioService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma unidade de negócio existente")
    public ResponseEntity<UnidadeNegocioResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody UnidadeNegocioRequestDto request) {
        return ResponseEntity.ok(unidadeNegocioService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma unidade de negócio por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        unidadeNegocioService.delete(id);
        return ResponseEntity.noContent().build();
    }
}