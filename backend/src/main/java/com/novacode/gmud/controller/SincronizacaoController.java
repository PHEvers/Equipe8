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

import com.novacode.gmud.dto.request.SincronizacaoRequestDto;
import com.novacode.gmud.dto.response.SincronizacaoResponseDto;
import com.novacode.gmud.service.SincronizacaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/sincronizacoes")
@Tag(name = "Sincronizações", description = "Consulta e manutenção de execuções de sincronização")
public class SincronizacaoController {

    private final SincronizacaoService sincronizacaoService;

    public SincronizacaoController(SincronizacaoService sincronizacaoService) {
        this.sincronizacaoService = sincronizacaoService;
    }

    @GetMapping
    @Operation(summary = "Lista sincronizações com paginação e filtros")
    public ResponseEntity<Page<SincronizacaoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "criadoEm") Pageable pageable,
            @RequestParam(required = false) UUID integracaoId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean comErros) {
        return ResponseEntity.ok(sincronizacaoService.findAll(
                pageable, integracaoId, status, comErros));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca sincronização por identificador")
    public ResponseEntity<SincronizacaoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(sincronizacaoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova sincronização")
    public ResponseEntity<SincronizacaoResponseDto> criar(
            @Valid @RequestBody SincronizacaoRequestDto request) {
        SincronizacaoResponseDto created = sincronizacaoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma sincronização existente")
    public ResponseEntity<SincronizacaoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody SincronizacaoRequestDto request) {
        return ResponseEntity.ok(sincronizacaoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma sincronização por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        sincronizacaoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}