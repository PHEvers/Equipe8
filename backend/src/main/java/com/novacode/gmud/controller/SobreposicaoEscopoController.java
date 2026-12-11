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

import com.novacode.gmud.dto.request.SobreposicaoEscopoRequestDto;
import com.novacode.gmud.dto.response.SobreposicaoEscopoResponseDto;
import com.novacode.gmud.service.SobreposicaoEscopoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/sobreposicoes-escopo")
@Tag(name = "Sobreposições de Escopo", description = "Consulta e manutenção de sobreposições de escopo entre projetos")
public class SobreposicaoEscopoController {

    private final SobreposicaoEscopoService sobreposicaoEscopoService;

    public SobreposicaoEscopoController(SobreposicaoEscopoService sobreposicaoEscopoService) {
        this.sobreposicaoEscopoService = sobreposicaoEscopoService;
    }

    @GetMapping
    @Operation(summary = "Lista sobreposições de escopo com paginação e filtros")
    public ResponseEntity<Page<SobreposicaoEscopoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "detectadoEm") Pageable pageable,
            @RequestParam(required = false) UUID projetoOrigemId,
            @RequestParam(required = false) UUID projetoDestinoId,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(sobreposicaoEscopoService.findAll(
                pageable, projetoOrigemId, projetoDestinoId, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca sobreposição de escopo por identificador")
    public ResponseEntity<SobreposicaoEscopoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(sobreposicaoEscopoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova sobreposição de escopo")
    public ResponseEntity<SobreposicaoEscopoResponseDto> criar(
            @Valid @RequestBody SobreposicaoEscopoRequestDto request) {
        SobreposicaoEscopoResponseDto created = sobreposicaoEscopoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma sobreposição de escopo existente")
    public ResponseEntity<SobreposicaoEscopoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody SobreposicaoEscopoRequestDto request) {
        return ResponseEntity.ok(sobreposicaoEscopoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma sobreposição de escopo por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        sobreposicaoEscopoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}