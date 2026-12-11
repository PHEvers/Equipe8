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

import com.novacode.gmud.dto.request.KanbanCardHistoricoRequestDto;
import com.novacode.gmud.dto.response.KanbanCardHistoricoResponseDto;
import com.novacode.gmud.service.KanbanCardHistoricoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/kanban-card-historicos")
@Tag(name = "Histórico de Card Kanban", description = "Consulta e manutenção do histórico de movimentações em cards Kanban")
public class KanbanCardHistoricoController {

    private final KanbanCardHistoricoService kanbanCardHistoricoService;

    public KanbanCardHistoricoController(KanbanCardHistoricoService kanbanCardHistoricoService) {
        this.kanbanCardHistoricoService = kanbanCardHistoricoService;
    }

    @GetMapping
    @Operation(summary = "Lista históricos de cards Kanban com paginação e filtros")
    public ResponseEntity<Page<KanbanCardHistoricoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "alteradoEm") Pageable pageable,
            @RequestParam(required = false) UUID cardId,
            @RequestParam(required = false) UUID colunaOrigemId,
            @RequestParam(required = false) UUID colunaDestinoId,
            @RequestParam(required = false) UUID usuarioId) {
        return ResponseEntity.ok(kanbanCardHistoricoService.findAll(
                pageable, cardId, colunaOrigemId, colunaDestinoId, usuarioId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca histórico de card Kanban por identificador")
    public ResponseEntity<KanbanCardHistoricoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(kanbanCardHistoricoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo registro de histórico em card Kanban")
    public ResponseEntity<KanbanCardHistoricoResponseDto> criar(
            @Valid @RequestBody KanbanCardHistoricoRequestDto request) {
        KanbanCardHistoricoResponseDto created = kanbanCardHistoricoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um registro de histórico em card Kanban existente")
    public ResponseEntity<KanbanCardHistoricoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody KanbanCardHistoricoRequestDto request) {
        return ResponseEntity.ok(kanbanCardHistoricoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um registro de histórico em card Kanban por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        kanbanCardHistoricoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}