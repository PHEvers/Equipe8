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

import com.novacode.gmud.dto.request.TarefaResponsavelRequestDto;
import com.novacode.gmud.dto.response.TarefaResponsavelResponseDto;
import com.novacode.gmud.service.TarefaResponsavelService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tarefa-responsaveis")
@Tag(name = "Responsáveis de Tarefa", description = "Consulta e manutenção de responsáveis atribuídos a tarefas")
public class TarefaResponsavelController {

    private final TarefaResponsavelService tarefaResponsavelService;

    public TarefaResponsavelController(TarefaResponsavelService tarefaResponsavelService) {
        this.tarefaResponsavelService = tarefaResponsavelService;
    }

    @GetMapping
    @Operation(summary = "Lista responsáveis de tarefa com paginação e filtros")
    public ResponseEntity<Page<TarefaResponsavelResponseDto>> listar(
            @PageableDefault(size = 20, sort = "atribuidoEm") Pageable pageable,
            @RequestParam(required = false) UUID tarefaId,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) String papelTarefa,
            @RequestParam(required = false) Boolean responsavelPrincipal) {
        return ResponseEntity.ok(tarefaResponsavelService.findAll(
                pageable, tarefaId, userId, papelTarefa, responsavelPrincipal));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca responsável de tarefa por identificador")
    public ResponseEntity<TarefaResponsavelResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(tarefaResponsavelService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Atribui um novo responsável a uma tarefa")
    public ResponseEntity<TarefaResponsavelResponseDto> criar(
            @Valid @RequestBody TarefaResponsavelRequestDto request) {
        TarefaResponsavelResponseDto created = tarefaResponsavelService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza a atribuição de responsável de tarefa")
    public ResponseEntity<TarefaResponsavelResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody TarefaResponsavelRequestDto request) {
        return ResponseEntity.ok(tarefaResponsavelService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove a atribuição de responsável de tarefa por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        tarefaResponsavelService.delete(id);
        return ResponseEntity.noContent().build();
    }
}