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

import com.novacode.gmud.dto.request.AnexoRequestDto;
import com.novacode.gmud.dto.response.AnexoResponseDto;
import com.novacode.gmud.service.AnexoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/anexos")
@Tag(name = "Anexos", description = "Consulta e manutenção de anexos")
public class AnexoController {

    private final AnexoService anexoService;

    public AnexoController(AnexoService anexoService) {
        this.anexoService = anexoService;
    }

    @GetMapping
    @Operation(summary = "Lista anexos com paginação e filtros")
    public ResponseEntity<Page<AnexoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nomeArquivo") Pageable pageable,
            @RequestParam(required = false) UUID tarefaId,
            @RequestParam(required = false) UUID kanbanCardId,
            @RequestParam(required = false) UUID timesheetItemId,
            @RequestParam(required = false) UUID enviadoPorId,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String nomeArquivo) {
        return ResponseEntity.ok(anexoService.findAll(
                pageable, tarefaId, kanbanCardId, timesheetItemId, enviadoPorId, categoria, nomeArquivo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca anexo por identificador")
    public ResponseEntity<AnexoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(anexoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo anexo")
    public ResponseEntity<AnexoResponseDto> criar(@Valid @RequestBody AnexoRequestDto request) {
        AnexoResponseDto created = anexoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um anexo existente")
    public ResponseEntity<AnexoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody AnexoRequestDto request) {
        return ResponseEntity.ok(anexoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um anexo por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        anexoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}