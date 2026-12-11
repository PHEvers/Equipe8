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

import com.novacode.gmud.dto.request.KanbanCardLabelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelResponseDto;
import com.novacode.gmud.service.KanbanCardLabelService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/kanban-card-labels")
@Tag(name = "Rótulos Kanban", description = "Consulta e manutenção de rótulos de cards Kanban")
public class KanbanCardLabelController {

    private final KanbanCardLabelService kanbanCardLabelService;

    public KanbanCardLabelController(KanbanCardLabelService kanbanCardLabelService) {
        this.kanbanCardLabelService = kanbanCardLabelService;
    }

    @GetMapping
    @Operation(summary = "Lista rótulos de cards Kanban com paginação e filtros")
    public ResponseEntity<Page<KanbanCardLabelResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @RequestParam(required = false) UUID boardId,
            @RequestParam(required = false) String nome) {
        return ResponseEntity.ok(kanbanCardLabelService.findAll(
                pageable, boardId, nome));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca rótulo de card Kanban por identificador")
    public ResponseEntity<KanbanCardLabelResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(kanbanCardLabelService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo rótulo de card Kanban")
    public ResponseEntity<KanbanCardLabelResponseDto> criar(
            @Valid @RequestBody KanbanCardLabelRequestDto request) {
        KanbanCardLabelResponseDto created = kanbanCardLabelService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um rótulo de card Kanban existente")
    public ResponseEntity<KanbanCardLabelResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody KanbanCardLabelRequestDto request) {
        return ResponseEntity.ok(kanbanCardLabelService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um rótulo de card Kanban por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        kanbanCardLabelService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
