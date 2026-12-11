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

import com.novacode.gmud.dto.request.RiscoProjetoRequestDto;
import com.novacode.gmud.dto.response.RiscoProjetoResponseDto;
import com.novacode.gmud.service.RiscoProjetoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping({"/api/v1/riscos-projeto", "/api/v1/riscos"})
@Tag(name = "Riscos de Projeto", description = "Consulta e manutenção de riscos associados a projetos")
public class RiscoProjetoController {

    private final RiscoProjetoService riscoProjetoService;

    public RiscoProjetoController(RiscoProjetoService riscoProjetoService) {
        this.riscoProjetoService = riscoProjetoService;
    }

    @GetMapping
    @Operation(summary = "Lista riscos de projeto com paginação e filtros")
    public ResponseEntity<Page<RiscoProjetoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "identificadoEm") Pageable pageable,
            @RequestParam(required = false) UUID projetoId,
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String causaRaiz,
            @RequestParam(required = false) String severidade,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(riscoProjetoService.findAll(
                pageable, projetoId, titulo, causaRaiz, severidade, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca risco de projeto por identificador")
    public ResponseEntity<RiscoProjetoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(riscoProjetoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo risco de projeto")
    public ResponseEntity<RiscoProjetoResponseDto> criar(
            @Valid @RequestBody RiscoProjetoRequestDto request) {
        RiscoProjetoResponseDto created = riscoProjetoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um risco de projeto existente")
    public ResponseEntity<RiscoProjetoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody RiscoProjetoRequestDto request) {
        return ResponseEntity.ok(riscoProjetoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um risco de projeto por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        riscoProjetoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
