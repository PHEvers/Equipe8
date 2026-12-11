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

import com.novacode.gmud.dto.request.ContratoRequestDto;
import com.novacode.gmud.dto.response.ContratoResponseDto;
import com.novacode.gmud.service.ContratoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/contratos")
@Tag(name = "Contratos", description = "Consulta e manutenção de contratos")
public class ContratoController {

    private final ContratoService contratoService;

    public ContratoController(ContratoService contratoService) {
        this.contratoService = contratoService;
    }

    @GetMapping
    @Operation(summary = "Lista contratos com paginação e filtros")
    public ResponseEntity<Page<ContratoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable,
            @RequestParam(required = false) UUID clienteId,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String modeloCobranca,
            @RequestParam(required = false) String moeda,
            @RequestParam(required = false) LocalDate dataInicioApos,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(contratoService.findAll(
                pageable, clienteId, codigo, nome, modeloCobranca, moeda, dataInicioApos, ativo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca contrato por identificador")
    public ResponseEntity<ContratoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(contratoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo contrato")
    public ResponseEntity<ContratoResponseDto> criar(@Valid @RequestBody ContratoRequestDto request) {
        ContratoResponseDto created = contratoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um contrato existente")
    public ResponseEntity<ContratoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody ContratoRequestDto request) {
        return ResponseEntity.ok(contratoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um contrato por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        contratoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}