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

import com.novacode.gmud.dto.request.KanbanColunaRequestDto;
import com.novacode.gmud.dto.response.KanbanColunaResponseDto;
import com.novacode.gmud.service.KanbanColunaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/kanban-colunas")
@Tag(name = "Colunas Kanban", description = "Consulta e manutenção de colunas de quadros Kanban")
public class KanbanColunaController {

    private final KanbanColunaService kanbanColunaService;

    public KanbanColunaController(KanbanColunaService kanbanColunaService) {
        this.kanbanColunaService = kanbanColunaService;
    }

    @GetMapping
    @Operation(summary = "Lista colunas Kanban com paginação e filtros")
    public ResponseEntity<Page<KanbanColunaResponseDto>> listar(
            @PageableDefault(size = 20, sort = "ordem") Pageable pageable,
            @RequestParam(required = false) UUID boardId,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String tipoColuna,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(kanbanColunaService.findAll(
                pageable, boardId, codigo, nome, categoria, tipoColuna, ativo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca coluna Kanban por identificador")
    public ResponseEntity<KanbanColunaResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(kanbanColunaService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova coluna Kanban")
    public ResponseEntity<KanbanColunaResponseDto> criar(@Valid @RequestBody KanbanColunaRequestDto request) {
        KanbanColunaResponseDto created = kanbanColunaService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma coluna Kanban existente")
    public ResponseEntity<KanbanColunaResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody KanbanColunaRequestDto request) {
        return ResponseEntity.ok(kanbanColunaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma coluna Kanban por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        kanbanColunaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
