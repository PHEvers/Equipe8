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

import com.novacode.gmud.dto.request.SprintRequestDto;
import com.novacode.gmud.dto.response.SprintResponseDto;
import com.novacode.gmud.service.SprintService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/sprints")
@Tag(name = "Sprints", description = "Consulta e manutenção de sprints")
public class SprintController {

    private final SprintService sprintService;

    public SprintController(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @GetMapping
    @Operation(summary = "Lista sprints com paginação e filtros")
    public ResponseEntity<Page<SprintResponseDto>> listar(
            @PageableDefault(size = 20, sort = "dataInicio") Pageable pageable,
            @RequestParam(required = false) UUID unidadeNegocioId,
            @RequestParam(required = false) UUID equipeId,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(sprintService.findAll(
                pageable, unidadeNegocioId, equipeId, nome, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca sprint por identificador")
    public ResponseEntity<SprintResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(sprintService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova sprint")
    public ResponseEntity<SprintResponseDto> criar(@Valid @RequestBody SprintRequestDto request) {
        SprintResponseDto created = sprintService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma sprint existente")
    public ResponseEntity<SprintResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody SprintRequestDto request) {
        return ResponseEntity.ok(sprintService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma sprint por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        sprintService.delete(id);
        return ResponseEntity.noContent().build();
    }
}