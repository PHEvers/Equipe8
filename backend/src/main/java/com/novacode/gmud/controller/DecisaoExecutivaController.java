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

import com.novacode.gmud.dto.request.DecisaoExecutivaRequestDto;
import com.novacode.gmud.dto.response.DecisaoExecutivaResponseDto;
import com.novacode.gmud.service.DecisaoExecutivaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/decisoes-executivas")
@Tag(name = "Decisões Executivas", description = "Consulta e manutenção de decisões executivas")
public class DecisaoExecutivaController {

    private final DecisaoExecutivaService decisaoExecutivaService;

    public DecisaoExecutivaController(DecisaoExecutivaService decisaoExecutivaService) {
        this.decisaoExecutivaService = decisaoExecutivaService;
    }

    @GetMapping
    @Operation(summary = "Lista decisões executivas com paginação e filtros")
    public ResponseEntity<Page<DecisaoExecutivaResponseDto>> listar(
            @PageableDefault(size = 20, sort = "decididoEm") Pageable pageable,
            @RequestParam(required = false) UUID unidadeNegocioId,
            @RequestParam(required = false) UUID projetoId,
            @RequestParam(required = false) UUID sobreposicaoId,
            @RequestParam(required = false) UUID riscoId,
            @RequestParam(required = false) UUID decididoPorId,
            @RequestParam(required = false) String tipoDecisao,
            @RequestParam(required = false) Boolean unidadesNotificadas) {
        return ResponseEntity.ok(decisaoExecutivaService.findAll(
                pageable, unidadeNegocioId, projetoId, sobreposicaoId, riscoId,
                decididoPorId, tipoDecisao, unidadesNotificadas));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca decisão executiva por identificador")
    public ResponseEntity<DecisaoExecutivaResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(decisaoExecutivaService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova decisão executiva")
    public ResponseEntity<DecisaoExecutivaResponseDto> criar(
            @Valid @RequestBody DecisaoExecutivaRequestDto request) {
        DecisaoExecutivaResponseDto created = decisaoExecutivaService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma decisão executiva existente")
    public ResponseEntity<DecisaoExecutivaResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody DecisaoExecutivaRequestDto request) {
        return ResponseEntity.ok(decisaoExecutivaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma decisão executiva por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        decisaoExecutivaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}