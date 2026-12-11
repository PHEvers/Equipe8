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

import com.novacode.gmud.dto.request.KanbanCardLabelRelRequestDto;
import com.novacode.gmud.dto.response.KanbanCardLabelRelResponseDto;
import com.novacode.gmud.service.KanbanCardLabelRelService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/kanban-card-label-rels")
@Tag(name = "Rótulos de Card Kanban", description = "Consulta e manutenção de vínculos entre cards Kanban e rótulos")
public class KanbanCardLabelRelController {

    private final KanbanCardLabelRelService kanbanCardLabelRelService;

    public KanbanCardLabelRelController(KanbanCardLabelRelService kanbanCardLabelRelService) {
        this.kanbanCardLabelRelService = kanbanCardLabelRelService;
    }

    @GetMapping
    @Operation(summary = "Lista vínculos de rótulos em cards Kanban com paginação e filtros")
    public ResponseEntity<Page<KanbanCardLabelRelResponseDto>> listar(
            @PageableDefault(size = 20, sort = "id") Pageable pageable,
            @RequestParam(required = false) UUID cardId,
            @RequestParam(required = false) UUID labelId) {
        return ResponseEntity.ok(kanbanCardLabelRelService.findAll(pageable, cardId, labelId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca vínculo de rótulo em card Kanban por identificador")
    public ResponseEntity<KanbanCardLabelRelResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(kanbanCardLabelRelService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo vínculo de rótulo em card Kanban")
    public ResponseEntity<KanbanCardLabelRelResponseDto> criar(
            @Valid @RequestBody KanbanCardLabelRelRequestDto request) {
        KanbanCardLabelRelResponseDto created = kanbanCardLabelRelService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um vínculo de rótulo em card Kanban existente")
    public ResponseEntity<KanbanCardLabelRelResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody KanbanCardLabelRelRequestDto request) {
        return ResponseEntity.ok(kanbanCardLabelRelService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um vínculo de rótulo em card Kanban por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        kanbanCardLabelRelService.delete(id);
        return ResponseEntity.noContent().build();
    }
}