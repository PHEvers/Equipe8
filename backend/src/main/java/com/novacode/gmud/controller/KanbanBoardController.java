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

import com.novacode.gmud.dto.request.KanbanBoardRequestDto;
import com.novacode.gmud.dto.response.KanbanBoardResponseDto;
import com.novacode.gmud.service.KanbanBoardService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/kanban-boards")
@Tag(name = "Quadros Kanban", description = "Consulta e manutenção de quadros Kanban")
public class KanbanBoardController {

    private final KanbanBoardService kanbanBoardService;

    public KanbanBoardController(KanbanBoardService kanbanBoardService) {
        this.kanbanBoardService = kanbanBoardService;
    }

    @GetMapping
    @Operation(summary = "Lista quadros Kanban com paginação e filtros")
    public ResponseEntity<Page<KanbanBoardResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @RequestParam(required = false) UUID unidadeNegocioId,
            @RequestParam(required = false) UUID equipeId,
            @RequestParam(required = false) UUID projetoId,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(kanbanBoardService.findAll(
                pageable, unidadeNegocioId, equipeId, projetoId, codigo, nome, tipo, ativo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca quadro Kanban por identificador")
    public ResponseEntity<KanbanBoardResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(kanbanBoardService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo quadro Kanban")
    public ResponseEntity<KanbanBoardResponseDto> criar(@Valid @RequestBody KanbanBoardRequestDto request) {
        KanbanBoardResponseDto created = kanbanBoardService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um quadro Kanban existente")
    public ResponseEntity<KanbanBoardResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody KanbanBoardRequestDto request) {
        return ResponseEntity.ok(kanbanBoardService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um quadro Kanban por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        kanbanBoardService.delete(id);
        return ResponseEntity.noContent().build();
    }
}