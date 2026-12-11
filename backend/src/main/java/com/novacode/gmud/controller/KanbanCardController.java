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

import com.novacode.gmud.dto.request.KanbanCardRequestDto;
import com.novacode.gmud.dto.response.KanbanCardResponseDto;
import com.novacode.gmud.service.KanbanCardService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/kanban-cards")
@Tag(name = "Cards Kanban", description = "Consulta e manutenção de cards Kanban")
public class KanbanCardController {

    private final KanbanCardService kanbanCardService;

    public KanbanCardController(KanbanCardService kanbanCardService) {
        this.kanbanCardService = kanbanCardService;
    }

    @GetMapping
    @Operation(summary = "Lista cards Kanban com paginação e filtros")
    public ResponseEntity<Page<KanbanCardResponseDto>> listar(
            @PageableDefault(size = 20, sort = "codigo") Pageable pageable,
            @RequestParam(required = false) UUID boardId,
            @RequestParam(required = false) UUID colunaId,
            @RequestParam(required = false) UUID tarefaId) {
        return ResponseEntity.ok(kanbanCardService.findAll(
                pageable, boardId, colunaId, tarefaId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca card Kanban por identificador")
    public ResponseEntity<KanbanCardResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(kanbanCardService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo card Kanban")
    public ResponseEntity<KanbanCardResponseDto> criar(@Valid @RequestBody KanbanCardRequestDto request) {
        KanbanCardResponseDto created = kanbanCardService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um card Kanban existente")
    public ResponseEntity<KanbanCardResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody KanbanCardRequestDto request) {
        return ResponseEntity.ok(kanbanCardService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um card Kanban por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        kanbanCardService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
