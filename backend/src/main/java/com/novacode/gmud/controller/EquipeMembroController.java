package com.novacode.gmud.controller;

import java.net.URI;
import java.time.LocalDate;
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

import com.novacode.gmud.dto.request.EquipeMembroRequestDto;
import com.novacode.gmud.dto.response.EquipeMembroResponseDto;
import com.novacode.gmud.service.EquipeMembroService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/equipe-membros")
@Tag(name = "Membros de Equipe", description = "Consulta e manutenção de membros de equipe")
public class EquipeMembroController {

    private final EquipeMembroService equipeMembroService;

    public EquipeMembroController(EquipeMembroService equipeMembroService) {
        this.equipeMembroService = equipeMembroService;
    }

    @GetMapping
    @Operation(summary = "Lista membros de equipe com paginação e filtros")
    public ResponseEntity<Page<EquipeMembroResponseDto>> listar(
            @PageableDefault(size = 20, sort = "papel") Pageable pageable,
            @RequestParam(required = false) UUID equipeId,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) LocalDate dataEntradaApos,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(equipeMembroService.findAll(
                pageable, equipeId, userId, dataEntradaApos, ativo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca membro de equipe por identificador")
    public ResponseEntity<EquipeMembroResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(equipeMembroService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo membro de equipe")
    public ResponseEntity<EquipeMembroResponseDto> criar(@Valid @RequestBody EquipeMembroRequestDto request) {
        EquipeMembroResponseDto created = equipeMembroService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um membro de equipe existente")
    public ResponseEntity<EquipeMembroResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody EquipeMembroRequestDto request) {
        return ResponseEntity.ok(equipeMembroService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um membro de equipe por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        equipeMembroService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
