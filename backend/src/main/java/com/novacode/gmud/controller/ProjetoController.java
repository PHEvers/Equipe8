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

import com.novacode.gmud.dto.request.ProjetoRequestDto;
import com.novacode.gmud.dto.response.ProjetoResponseDto;
import com.novacode.gmud.service.ProjetoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/projetos")
@Tag(name = "Projetos", description = "Consulta e manutenção de projetos")
public class ProjetoController {

    private final ProjetoService projetoService;

    public ProjetoController(ProjetoService projetoService) {
        this.projetoService = projetoService;
    }

    @GetMapping
    @Operation(summary = "Lista projetos com paginação e filtros")
    public ResponseEntity<Page<ProjetoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @RequestParam(required = false) UUID unidadeNegocioId,
            @RequestParam(required = false) UUID equipeId,
            @RequestParam(required = false) UUID clienteId,
            @RequestParam(required = false) UUID contratoId,
            @RequestParam(required = false) UUID gestorId,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String prioridade,
            @RequestParam(required = false) Boolean emRisco,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(projetoService.findAll(
                pageable, unidadeNegocioId, equipeId, clienteId, contratoId, gestorId,
                codigo, nome, status, prioridade, emRisco, ativo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca projeto por identificador")
    public ResponseEntity<ProjetoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(projetoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo projeto")
    public ResponseEntity<ProjetoResponseDto> criar(@Valid @RequestBody ProjetoRequestDto request) {
        ProjetoResponseDto created = projetoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um projeto existente")
    public ResponseEntity<ProjetoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody ProjetoRequestDto request) {
        return ResponseEntity.ok(projetoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um projeto por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        projetoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
