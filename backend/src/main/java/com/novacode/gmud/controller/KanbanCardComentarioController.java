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

import com.novacode.gmud.dto.request.KanbanCardComentarioRequestDto;
import com.novacode.gmud.dto.response.KanbanCardComentarioResponseDto;
import com.novacode.gmud.service.KanbanCardComentarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/kanban-card-comentarios")
@Tag(name = "Comentários de Card Kanban", description = "Consulta e manutenção de comentários em cards Kanban")
public class KanbanCardComentarioController {

    private final KanbanCardComentarioService kanbanCardComentarioService;

    public KanbanCardComentarioController(KanbanCardComentarioService kanbanCardComentarioService) {
        this.kanbanCardComentarioService = kanbanCardComentarioService;
    }

    @GetMapping
    @Operation(summary = "Lista comentários de cards Kanban com paginação e filtros")
    public ResponseEntity<Page<KanbanCardComentarioResponseDto>> listar(
            @PageableDefault(size = 20, sort = "comentario") Pageable pageable,
            @RequestParam(required = false) UUID cardId,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) String comentario) {
        return ResponseEntity.ok(kanbanCardComentarioService.findAll(
                pageable, cardId, userId, comentario));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca comentário de card Kanban por identificador")
    public ResponseEntity<KanbanCardComentarioResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(kanbanCardComentarioService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo comentário em card Kanban")
    public ResponseEntity<KanbanCardComentarioResponseDto> criar(
            @Valid @RequestBody KanbanCardComentarioRequestDto request) {
        KanbanCardComentarioResponseDto created = kanbanCardComentarioService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um comentário de card Kanban existente")
    public ResponseEntity<KanbanCardComentarioResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody KanbanCardComentarioRequestDto request) {
        return ResponseEntity.ok(kanbanCardComentarioService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um comentário de card Kanban por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        kanbanCardComentarioService.delete(id);
        return ResponseEntity.noContent().build();
    }
}