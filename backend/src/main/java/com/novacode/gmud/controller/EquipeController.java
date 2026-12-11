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

import com.novacode.gmud.dto.request.EquipeRequestDto;
import com.novacode.gmud.dto.response.EquipeResponseDto;
import com.novacode.gmud.service.EquipeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/equipes")
@Tag(name = "Equipes", description = "Consulta e manutenção de equipes")
public class EquipeController {

    private final EquipeService equipeService;

    public EquipeController(EquipeService equipeService) {
        this.equipeService = equipeService;
    }

    @GetMapping
    @Operation(summary = "Lista equipes com paginação e filtros")
    public ResponseEntity<Page<EquipeResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @RequestParam(required = false) UUID unidadeNegocioId,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Boolean ativa) {
        return ResponseEntity.ok(equipeService.findAll(
                pageable, unidadeNegocioId, codigo, nome, ativa));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca equipe por identificador")
    public ResponseEntity<EquipeResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(equipeService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova equipe")
    public ResponseEntity<EquipeResponseDto> criar(@Valid @RequestBody EquipeRequestDto request) {
        EquipeResponseDto created = equipeService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma equipe existente")
    public ResponseEntity<EquipeResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody EquipeRequestDto request) {
        return ResponseEntity.ok(equipeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma equipe por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        equipeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
