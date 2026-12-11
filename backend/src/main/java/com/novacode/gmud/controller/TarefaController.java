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

import com.novacode.gmud.dto.request.TarefaRequestDto;
import com.novacode.gmud.dto.response.TarefaResponseDto;
import com.novacode.gmud.service.TarefaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tarefas")
@Tag(name = "Tarefas", description = "Consulta e manutenção de tarefas")
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @GetMapping
    @Operation(summary = "Lista tarefas com paginação e filtros")
    public ResponseEntity<Page<TarefaResponseDto>> listar(
            @PageableDefault(size = 20, sort = "titulo") Pageable pageable,
            @RequestParam(required = false) UUID projetoId,
            @RequestParam(required = false) UUID epicoId,
            @RequestParam(required = false) UUID sprintId,
            @RequestParam(required = false) UUID integracaoId,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String prioridade,
            @RequestParam(required = false) Boolean bloqueada) {
        return ResponseEntity.ok(tarefaService.findAll(
                pageable, projetoId, epicoId, sprintId, integracaoId,
                codigo, titulo, status, tipo, prioridade, bloqueada));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca tarefa por identificador")
    public ResponseEntity<TarefaResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(tarefaService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova tarefa")
    public ResponseEntity<TarefaResponseDto> criar(@Valid @RequestBody TarefaRequestDto request) {
        TarefaResponseDto created = tarefaService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma tarefa existente")
    public ResponseEntity<TarefaResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody TarefaRequestDto request) {
        return ResponseEntity.ok(tarefaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma tarefa por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        tarefaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
